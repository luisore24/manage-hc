class ImageValidationError(Exception):
    """Error cuando una imagen no cumple las validaciones."""
    pass


class OCRProcessingError(Exception):
    """Error durante la ejecución del motor OCR."""
    pass