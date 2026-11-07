import os


# Tamaño máximo permitido por imagen: 10 MB.
MAX_IMAGE_SIZE_MB = int(
    os.getenv("OCR_MAX_IMAGE_SIZE_MB", "10")
)

MAX_IMAGE_SIZE_BYTES = (
    MAX_IMAGE_SIZE_MB * 1024 * 1024
)


# Lectura de archivos en bloques de 1 MB.
UPLOAD_CHUNK_SIZE = 1024 * 1024


# Máximo de píxeles permitidos por imagen.
MAX_IMAGE_PIXELS = int(
    os.getenv("OCR_MAX_IMAGE_PIXELS", "50000000")
)


# Extensiones permitidas.
ALLOWED_IMAGE_EXTENSIONS = {
    ".jpg",
    ".jpeg",
    ".png"
}


# Formatos reales permitidos.
ALLOWED_IMAGE_FORMATS = {
    "JPEG",
    "JPG",
    "PNG",
    "BMP"
}

OCR_WORKERS = int(
    os.getenv("OCR_WORKERS", "1")
)

if OCR_WORKERS < 1:
    raise ValueError(
        "OCR_WORKERS debe ser como mínimo 1."
    )