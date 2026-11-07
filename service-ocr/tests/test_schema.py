from pathlib import Path
import sys

# Identificar la raíz del proyecto.
PROJECT_ROOT = Path(__file__).resolve().parents[1]

# Agregar la raíz al mecanismo de búsqueda de Python.
sys.path.insert(0, str(PROJECT_ROOT))

from app.schemas.ocr_models import (
    BatchMetadata,
    OCRBatchResponse
)


def main():

    metadata = BatchMetadata.model_validate({
        "requestId": "REQ-000125-03",
        "documentId": "DOC-000125",
        "batchId": "BATCH-03",
        "pages": [
            {
                "pageNumber": 11,
                "filePartName": "page_11"
            },
            {
                "pageNumber": 12,
                "filePartName": "page_12"
            }
        ]
    })

    print("METADATOS VALIDADOS:")
    print(metadata.model_dump_json(by_alias=True, indent=4))

    response = OCRBatchResponse.model_validate({
        "requestId": metadata.request_id,
        "documentId": metadata.document_id,
        "batchId": metadata.batch_id,
        "status": "COMPLETED",
        "totalPages": 2,
        "processedPages": 2,
        "failedPages": 0,
        "pages": [
            {
                "pageNumber": 11,
                "status": "COMPLETED",
                "lines": [
                    {
                        "lineNumber": 1,
                        "text": "GESTION HUMANA",
                        "confidence": 0.9985,
                        "coordinates": [560, 113, 683, 132]
                    }
                ],
                "error": None
            },
            {
                "pageNumber": 12,
                "status": "COMPLETED",
                "lines": [],
                "error": None
            }
        ],
        "engine": "PaddleOCR",
        "engineVersion": "3.7.0"
    })

    print("\nRESPUESTA JSON:")
    print(response.model_dump_json(
        by_alias=True,
        indent=4
    ))


if __name__ == "__main__":
    main()