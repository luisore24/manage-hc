import os
from pathlib import Path

# Debe configurarse antes de importar PaddleOCR.
os.environ.setdefault(
    "PADDLE_PDX_ENABLE_MKLDNN_BYDEFAULT",
    "False"
)

from paddleocr import PaddleOCR


class OCRService:

    def __init__(self):
        # Inicializamos el motor una sola vez.
        self.ocr = PaddleOCR(
            lang="es",
            device="cpu",
            engine="paddle",
            use_doc_orientation_classify=False,
            use_doc_unwarping=False,
            use_textline_orientation=False
        )

    def process_image(self, image_path: str) -> list[dict]:
        path = Path(image_path)

        # Validamos que exista un archivo.
        if not path.exists():
            raise FileNotFoundError(
                f"No se encontró la imagen: {path}"
            )

        if not path.is_file():
            raise ValueError(
                f"La ruta no corresponde a un archivo: {path}"
            )

        # Ejecutamos el reconocimiento OCR.
        results = self.ocr.predict(str(path))

        if not results:
            return []

        result = results[0]

        texts = result.get("rec_texts", [])
        scores = result.get("rec_scores", [])
        boxes = result.get("rec_boxes", [])

        # Evitamos perder información silenciosamente.
        if not (len(texts) == len(scores) == len(boxes)):
            raise RuntimeError(
                "Los resultados OCR tienen cantidades "
                "diferentes de textos, puntuaciones y coordenadas."
            )

        recognized_lines = []

        for index, (text, score, box) in enumerate(
            zip(texts, scores, boxes),
            start=1
        ):
            recognized_lines.append({
                "line_number": index,
                "text": str(text),
                "confidence": float(score),
                "coordinates": self._convert_coordinates(box)
            })

        return recognized_lines

    @staticmethod
    def _convert_coordinates(box) -> list:
        """
        Convierte las coordenadas a tipos nativos de Python,
        compatibles con la serialización JSON.
        """
        if hasattr(box, "tolist"):
            box = box.tolist()

        return list(box)
