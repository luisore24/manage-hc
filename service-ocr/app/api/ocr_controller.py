import logging
import tempfile

from functools import lru_cache
from pathlib import Path

from fastapi import APIRouter, HTTPException, Request
from starlette.datastructures import UploadFile
from starlette.concurrency import run_in_threadpool

from importlib.metadata import version, PackageNotFoundError

from PIL import Image

from app.core.config import (
    MAX_IMAGE_SIZE_BYTES,
    MAX_IMAGE_PIXELS,
    UPLOAD_CHUNK_SIZE,
    ALLOWED_IMAGE_EXTENSIONS,
    ALLOWED_IMAGE_FORMATS
)

import asyncio

from app.services.ocr_executor import (
    ocr_executor,
    process_image_in_worker
)

from app.schemas.ocr_models import (
    BatchMetadata,
    OCRBatchResponse,
    OCRPageResult,
    OCRLine
)
from app.services.ocr_service import OCRService


logger = logging.getLogger(__name__)

router = APIRouter(
    prefix="/api/v1/ocr",
    tags=["OCR"]
)


# Inicializar PaddleOCR una sola vez por proceso.
""" @lru_cache(maxsize=1)
def get_ocr_service() -> OCRService:
    logger.info("Inicializando motor PaddleOCR...")
    return OCRService()
 """

def get_engine_version() -> str:
    try:
        return version("paddleocr")
    except PackageNotFoundError:
        return "unknown"


async def save_and_validate_image(upload: UploadFile) -> Path:
    """
    Guarda temporalmente una imagen y valida:
    - Extensión.
    - Tamaño máximo.
    - Formato real.
    - Dimensiones.
    - Integridad de la imagen.
    """

    filename = upload.filename or ""
    extension = Path(filename).suffix.lower()

    if extension not in ALLOWED_IMAGE_EXTENSIONS:
        raise ValueError(
            "La extensión del archivo no está permitida."
        )

    expected_formats = {
        ".jpg": "JPEG",
        ".jpeg": "JPEG",
        ".png": "PNG"
    }

    expected_format = expected_formats[extension]

    temp_file = tempfile.NamedTemporaryFile(
        suffix=extension,
        delete=False
    )

    temp_path = Path(temp_file.name)
    total_size = 0

    try:
        # Leer progresivamente para evitar cargar
        # toda la imagen en memoria.
        while True:

            chunk = await upload.read(UPLOAD_CHUNK_SIZE)

            if not chunk:
                break

            total_size += len(chunk)

            if total_size > MAX_IMAGE_SIZE_BYTES:
                raise ValueError(
                    "La imagen supera el tamaño máximo permitido."
                )

            temp_file.write(chunk)

        temp_file.close()

        if total_size == 0:
            raise ValueError(
                "El archivo recibido está vacío."
            )

        # Verificar que el contenido sea una imagen válida.
        with Image.open(temp_path) as image:

            actual_format = image.format
            width, height = image.size

            if actual_format not in ALLOWED_IMAGE_FORMATS:
                raise ValueError(
                    "El contenido no corresponde a un formato de imagen permitido."
                )

            if actual_format != expected_format:
                raise ValueError(
                    "La extensión no coincide con el formato real de la imagen."
                )

            if width * height > MAX_IMAGE_PIXELS:
                raise ValueError(
                    "Las dimensiones de la imagen superan el límite permitido."
                )

            if getattr(image, "n_frames", 1) != 1:
                raise ValueError(
                    "No se permiten imágenes con múltiples fotogramas."
                )

            image.verify()

        return temp_path

    except Exception:
        if not temp_file.closed:
            temp_file.close()

        if temp_path.exists():
            temp_path.unlink()

        raise


@router.post(
    "/batches",
    response_model=OCRBatchResponse
)
async def process_batch(request: Request):

    # -------------------------------------------------
    # 1. Recibir formulario multipart
    # -------------------------------------------------

    form = await request.form()

    metadata_raw = form.get("metadata")

    if not isinstance(metadata_raw, str):
        raise HTTPException(
            status_code=422,
            detail="Falta el campo metadata en la solicitud."
        )

    # -------------------------------------------------
    # 2. Validar metadatos
    # -------------------------------------------------

    try:
        metadata = BatchMetadata.model_validate_json(
            metadata_raw
        )
    except Exception as exc:
        raise HTTPException(
            status_code=422,
            detail=f"Metadatos inválidos: {exc}"
        ) from exc

    # -------------------------------------------------
    # 3. Inicializar servicio OCR
    # -------------------------------------------------

    """ try:
        ocr_service = await run_in_threadpool(
            get_ocr_service
        )
    except Exception as exc:
        logger.exception("No se pudo inicializar PaddleOCR.")

        raise HTTPException(
            status_code=503,
            detail="El motor OCR no está disponible."
        ) from exc """

    # -------------------------------------------------
    # 4. Procesar páginas del lote
    # -------------------------------------------------

    page_results = []

    loop = asyncio.get_running_loop()

    for page in metadata.pages:

        upload = form.get(page.file_part_name)

        if not isinstance(upload, UploadFile):
            raise HTTPException(
                status_code=422,
                detail=(
                    f"No se recibió el archivo "
                    f"correspondiente a la página "
                    f"{page.page_number}."
                )
            )

        temp_path = None

        try:
            # Guardar y validar la imagen recibida.
            temp_path = await save_and_validate_image(upload)
            

            # Ejecutar OCR en un hilo de trabajo.
            """ lines = await run_in_threadpool(
                ocr_service.process_image,
                str(temp_path)
            ) """

            

            lines = await loop.run_in_executor(
                ocr_executor,
                process_image_in_worker,
                str(temp_path)
        )

            # Convertir resultado del servicio al esquema.
            ocr_lines = [
                OCRLine(
                    lineNumber=index,
                    text=line["text"],
                    confidence=line["confidence"],
                    coordinates=line["coordinates"]
                )
                for index, line in enumerate(
                    lines,
                    start=1
                )
            ]

            page_results.append(
                OCRPageResult(
                    pageNumber=page.page_number,
                    status="COMPLETED",
                    lines=ocr_lines,
                    error=None
                )
            )

        except Exception:

            logger.exception(
                "Error procesando documento %s, lote %s, página %s",
                metadata.document_id,
                metadata.batch_id,
                page.page_number
            )

            page_results.append(
                OCRPageResult(
                    pageNumber=page.page_number,
                    status="FAILED",
                    lines=[],
                    error=(
                        "No fue posible procesar la página. "
                        "Revisar los registros del servicio OCR."
                    )
                )
            )

        finally:
            # Eliminar imagen temporal.
            if temp_path and temp_path.exists():
                temp_path.unlink()

            await upload.close()

    # -------------------------------------------------
    # 5. Calcular estado general del lote
    # -------------------------------------------------

    total_pages = len(metadata.pages)

    failed_pages = sum(
        1 for page in page_results
        if page.status == "FAILED"
    )

    processed_pages = total_pages - failed_pages

    if failed_pages == 0:
        batch_status = "COMPLETED"

    elif processed_pages == 0:
        batch_status = "FAILED"

    else:
        batch_status = "PARTIAL_SUCCESS"

    # -------------------------------------------------
    # 6. Construir respuesta
    # -------------------------------------------------

    return OCRBatchResponse(
        requestId=metadata.request_id,
        documentId=metadata.document_id,
        batchId=metadata.batch_id,
        status=batch_status,
        totalPages=total_pages,
        processedPages=processed_pages,
        failedPages=failed_pages,
        pages=page_results,
        engine="PaddleOCR",
        engineVersion=get_engine_version()
    )