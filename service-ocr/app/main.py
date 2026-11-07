import logging

logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s | %(levelname)s | %(name)s | %(threadName)s | %(message)s",
    force=True
)

from fastapi import FastAPI

from app.api.ocr_controller import router as ocr_router


app = FastAPI(
    title="INSN OCR Service",
    description=(
        "Servicio de digitalización OCR para Historias Clínicas "
        "en el Instituto Nacional de Salud del Niño (INSN)."
    ),
    version="1.0.0"
)


# Registrar las rutas del servicio OCR.
app.include_router(ocr_router)


@app.get("/health", tags=["Health"])
async def health_check():
    return {
        "status": "UP",
        "service": "OCR Service"
    }