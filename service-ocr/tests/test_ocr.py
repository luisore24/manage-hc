import json
from pathlib import Path
import sys

PROJECT_ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(PROJECT_ROOT))

from app.services.ocr_service import OCRService


def main():
    image_path = (
        PROJECT_ROOT
        / "tests"
        / "images"
        / "imagen_1.jpg"
    )

    output_dir = PROJECT_ROOT / "tests" / "output"
    output_dir.mkdir(parents=True, exist_ok=True)

    print("Inicializando servicio OCR...")

    ocr_service = OCRService()

    print(f"Procesando imagen: {image_path.name}")

    results = ocr_service.process_image(str(image_path))

    print("\n========== RESULTADO OCR ==========\n")

    for line in results:
        print(f"Línea {line['line_number']}: {line['text']}")
        print(f"Confianza: {line['confidence']:.4f}")
        print(f"Coordenadas: {line['coordinates']}")
        print("----------------------------------")

    output_file = output_dir / "resultado_ocr.json"

    with output_file.open("w", encoding="utf-8") as file:
        json.dump(
            results,
            file,
            ensure_ascii=False,
            indent=4
        )

    print("\n========== RESUMEN ==========")
    print(f"Total de líneas: {len(results)}")

    if results:
        average_confidence = sum(
            line["confidence"] for line in results
        ) / len(results)

        print(
            f"Confianza promedio: {average_confidence:.4f}"
        )

    print(f"Archivo generado: {output_file}")


if __name__ == "__main__":
    main()
