import logging
import threading

from concurrent.futures import ThreadPoolExecutor

from app.core.config import OCR_WORKERS
from app.services.ocr_service import OCRService


logger = logging.getLogger(__name__)

# Cada hilo tendrá su propia instancia OCR.
_thread_local = threading.local()

def get_worker_ocr_service() -> OCRService:

    if not hasattr(_thread_local, "ocr_service"):

        logger.info(
            "Inicializando instancia PaddleOCR para el worker %s",
            threading.current_thread().name
        )

        _thread_local.ocr_service = OCRService()

    return _thread_local.ocr_service


def process_image_in_worker(image_path: str) -> list[dict]:
    worker_name = threading.current_thread().name

    logger.info("INICIO OCR - Worker: %s", worker_name)

    try:
        ocr_service = get_worker_ocr_service()

        logger.info("EJECUTANDO OCR - Worker: %s", worker_name)

        return ocr_service.process_image(image_path)

    finally:
        logger.info("FIN OCR - Worker: %s", worker_name)


# Pool dedicado para el procesamiento OCR.
ocr_executor = ThreadPoolExecutor(
    max_workers=OCR_WORKERS,
    thread_name_prefix="ocr-worker"
)


logger.info(
    "Administrador OCR iniciado con %s workers",
    OCR_WORKERS
)