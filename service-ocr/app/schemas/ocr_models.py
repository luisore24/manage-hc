from typing import Literal

from pydantic import BaseModel, ConfigDict, Field, model_validator


class BaseSchema(BaseModel):
    model_config = ConfigDict(
        populate_by_name=True,
        extra="forbid"
    )


# =====================================================
# DATOS DE ENTRADA
# =====================================================

class PageBatchInput(BaseSchema):
    """
    Identifica una página del documento y el nombre
    de la imagen que Java enviará en el multipart.
    """

    page_number: int = Field(
        alias="pageNumber",
        gt=0
    )

    file_part_name: str = Field(
        alias="filePartName",
        min_length=1
    )


class BatchMetadata(BaseSchema):
    """
    Metadatos generales de una solicitud OCR.
    """

    request_id: str = Field(
        alias="requestId",
        min_length=1
    )

    document_id: str = Field(
        alias="documentId",
        min_length=1
    )

    batch_id: str = Field(
        alias="batchId",
        min_length=1
    )

    pages: list[PageBatchInput] = Field(
        min_length=1
    )

    @model_validator(mode="after")
    def validate_unique_pages(self):
        page_numbers = [
            page.page_number for page in self.pages
        ]

        if len(page_numbers) != len(set(page_numbers)):
            raise ValueError(
                "El lote contiene números de página duplicados."
            )

        file_names = [
            page.file_part_name for page in self.pages
        ]

        if len(file_names) != len(set(file_names)):
            raise ValueError(
                "El lote contiene nombres de archivos duplicados."
            )

        return self


# =====================================================
# RESULTADOS OCR
# =====================================================

class OCRLine(BaseSchema):
    """
    Representa una línea de texto reconocida por PaddleOCR.
    """

    line_number: int = Field(
        alias="lineNumber",
        gt=0
    )

    text: str

    confidence: float = Field(
        ge=0.0,
        le=1.0
    )

    coordinates: list[float] = Field(
        min_length=4,
        max_length=4
    )


class OCRPageResult(BaseSchema):
    """
    Resultado del procesamiento de una página.
    """

    page_number: int = Field(
        alias="pageNumber",
        gt=0
    )

    status: Literal["COMPLETED", "FAILED"]

    lines: list[OCRLine] = Field(
        default_factory=list
    )

    error: str | None = None


# =====================================================
# RESPUESTA DEL LOTE
# =====================================================

class OCRBatchResponse(BaseSchema):
    """
    Respuesta completa que Python devuelve a Java.
    """

    request_id: str = Field(alias="requestId")

    document_id: str = Field(alias="documentId")

    batch_id: str = Field(alias="batchId")

    status: Literal[
        "COMPLETED",
        "PARTIAL_SUCCESS",
        "FAILED"
    ]

    total_pages: int = Field(
        alias="totalPages",
        ge=0
    )

    processed_pages: int = Field(
        alias="processedPages",
        ge=0
    )

    failed_pages: int = Field(
        alias="failedPages",
        ge=0
    )

    pages: list[OCRPageResult]

    engine: str = "PaddleOCR"

    engine_version: str = Field(
        alias="engineVersion"
    )