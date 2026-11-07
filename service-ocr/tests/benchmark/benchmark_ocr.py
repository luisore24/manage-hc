import argparse
import asyncio
import csv
import json
import mimetypes
import time
import uuid

from datetime import datetime
from pathlib import Path

import httpx

from metrics_collector import MetricsCollector


def parse_args():

    parser = argparse.ArgumentParser(
        description="Benchmark del servicio OCR"
    )

    parser.add_argument(
        "--url",
        default="http://127.0.0.1:8000/api/v1/ocr/batches"
    )

    parser.add_argument(
        "--server-pid",
        type=int,
        required=True,
        help="PID del proceso Uvicorn"
    )

    parser.add_argument(
        "--workers",
        type=int,
        required=True,
        help="Workers configurados al iniciar Uvicorn"
    )

    parser.add_argument(
        "--concurrency",
        type=int,
        default=2
    )

    parser.add_argument(
        "--requests",
        type=int,
        default=30
    )

    parser.add_argument(
        "--warmup",
        type=int,
        default=2
    )

    parser.add_argument(
        "--images",
        nargs="+",
        required=True
    )

    parser.add_argument(
        "--output",
        default="tests/benchmark/reports"
    )

    return parser.parse_args()


def validate_args(args):

    if args.workers < 1:
        raise ValueError("Workers debe ser como mínimo 1.")

    if args.concurrency < 1:
        raise ValueError("Concurrency debe ser como mínimo 1.")

    if args.requests < 1:
        raise ValueError("Requests debe ser como mínimo 1.")

    if args.warmup < 0:
        raise ValueError("Warmup no puede ser negativo.")

    if not args.images:
        raise ValueError("Debes proporcionar imágenes.")

    for image in args.images:

        if not Path(image).is_file():
            raise FileNotFoundError(
                f"No se encontró la imagen: {image}"
            )


async def send_request(client, url, image_path, index):

    image_path = Path(image_path)

    request_id = f"REQ-BENCH-{uuid.uuid4().hex[:12]}"
    document_id = f"DOC-BENCH-{index:05d}"
    batch_id = f"BATCH-BENCH-{index:05d}"

    file_part_name = "page_1"

    metadata = {
        "requestId": request_id,
        "documentId": document_id,
        "batchId": batch_id,
        "pages": [
            {
                "pageNumber": 1,
                "filePartName": file_part_name
            }
        ]
    }

    content_type = (
        mimetypes.guess_type(image_path.name)[0]
        or "application/octet-stream"
    )

    start = time.perf_counter()

    try:

        image_content = await asyncio.to_thread(
            image_path.read_bytes
        )

        response = await client.post(
            url,
            data={
                "metadata": json.dumps(metadata)
            },
            files={
                file_part_name: (
                    image_path.name,
                    image_content,
                    content_type
                )
            }
        )

        elapsed = time.perf_counter() - start

        try:
            body = response.json()
        except ValueError:
            body = {}

        batch_status = body.get("status", "UNKNOWN")

        successful = (
            response.status_code == 200
            and batch_status == "COMPLETED"
            and body.get("processedPages") == 1
            and body.get("failedPages") == 0
        )

        return {
            "request_id": request_id,
            "document_id": document_id,
            "image": image_path.name,
            "http_status": response.status_code,
            "batch_status": batch_status,
            "elapsed_seconds": round(elapsed, 4),
            "successful": successful,
            "error": (
                body.get("detail")
                or body.get("error")
                or ""
                if not successful
                else ""
            )
        }

    except Exception as exc:

        elapsed = time.perf_counter() - start

        return {
            "request_id": request_id,
            "document_id": document_id,
            "image": image_path.name,
            "http_status": 0,
            "batch_status": "ERROR",
            "elapsed_seconds": round(elapsed, 4),
            "successful": False,
            "error": str(exc)
        }


async def execute_requests(
    client,
    url,
    images,
    total_requests,
    concurrency,
    start_index=1
):

    semaphore = asyncio.Semaphore(concurrency)

    async def execute_one(index):

        async with semaphore:

            image = images[(index - 1) % len(images)]

            return await send_request(
                client,
                url,
                image,
                index
            )

    tasks = [
        execute_one(start_index + i)
        for i in range(total_requests)
    ]

    return await asyncio.gather(*tasks)


def save_request_results(results, output_file):

    if not results:
        return

    with open(
        output_file,
        "w",
        newline="",
        encoding="utf-8"
    ) as file:

        writer = csv.DictWriter(
            file,
            fieldnames=results[0].keys()
        )

        writer.writeheader()
        writer.writerows(results)


def save_metrics(metrics, output_file):

    samples = metrics["samples"]

    if not samples:
        return

    with open(
        output_file,
        "w",
        newline="",
        encoding="utf-8"
    ) as file:

        writer = csv.DictWriter(
            file,
            fieldnames=samples[0].keys()
        )

        writer.writeheader()
        writer.writerows(samples)


def calculate_summary(results, metrics, duration):

    successful = [
        result for result in results
        if result["successful"]
    ]

    failed = len(results) - len(successful)

    elapsed_times = [
        result["elapsed_seconds"]
        for result in successful
    ]

    elapsed_times.sort()

    avg_time = (
        sum(elapsed_times) / len(elapsed_times)
        if elapsed_times else 0
    )

    p95 = 0

    if elapsed_times:
        position = max(
            0,
            int(len(elapsed_times) * 0.95 + 0.999999) - 1
        )
        p95 = elapsed_times[position]

    total_pages = len(successful)

    return {
        "total_requests": len(results),
        "successful_requests": len(successful),
        "failed_requests": failed,
        "duration_seconds": round(duration, 2),
        "pages_per_minute": round(
            total_pages / duration * 60,
            2
        ) if duration > 0 else 0,
        "average_request_seconds": round(avg_time, 4),
        "p95_request_seconds": round(p95, 4),
        "cpu_avg_percent": round(
            metrics["cpu_avg_percent"], 2
        ),
        "cpu_max_percent": round(
            metrics["cpu_max_percent"], 2
        ),
        "ram_avg_mb": round(
            metrics["ram_avg_mb"], 2
        ),
        "ram_max_mb": round(
            metrics["ram_max_mb"], 2
        )
    }


async def main():

    args = parse_args()
    validate_args(args)

    images = [Path(path) for path in args.images]

    output_dir = Path(args.output)
    output_dir.mkdir(parents=True, exist_ok=True)

    timestamp = datetime.now().strftime(
        "%Y%m%d_%H%M%S"
    )

    print("\n========== OCR BENCHMARK ==========")
    print(f"Workers configurados: {args.workers}")
    print(f"Concurrencia HTTP: {args.concurrency}")
    print(f"Solicitudes: {args.requests}")
    print(f"Imágenes: {len(images)}")
    print("===================================\n")

    limits = httpx.Limits(
        max_connections=args.concurrency,
        max_keepalive_connections=args.concurrency
    )

    timeout = httpx.Timeout(
        300.0,
        connect=10.0
    )

    async with httpx.AsyncClient(
        limits=limits,
        timeout=timeout
    ) as client:

        # Verificar que el servidor esté disponible.
        health_response = await client.get(
            args.url.rsplit("/api/", 1)[0] + "/docs"
        )

        if health_response.status_code != 200:
            raise RuntimeError(
                "El servidor OCR no está disponible."
            )

        # Calentamiento: no se incluye en las métricas.
        if args.warmup > 0:

            print("Ejecutando calentamiento...")

            warmup_results = await execute_requests(
                client,
                args.url,
                images,
                args.warmup,
                min(args.concurrency, args.warmup),
                start_index=900000
            )

            if any(not item["successful"] for item in warmup_results):
                raise RuntimeError(
                    "Falló el calentamiento. "
                    "Revisa las respuestas del servicio."
                )

            print("Calentamiento completado.\n")

        collector = MetricsCollector(
            target_pid=args.server_pid
        )

        collector.start()

        print("Iniciando benchmark...")

        start = time.perf_counter()

        try:

            results = await execute_requests(
                client,
                args.url,
                images,
                args.requests,
                args.concurrency
            )

        finally:

            duration = time.perf_counter() - start

            collector.stop()

        metrics = collector.get_summary()

    summary = calculate_summary(
        results,
        metrics,
        duration
    )

    summary["workers"] = args.workers
    summary["concurrency"] = args.concurrency
    summary["images_used"] = len(images)
    summary["timestamp"] = timestamp

    request_file = output_dir / f"requests_{timestamp}.csv"
    metrics_file = output_dir / f"metrics_{timestamp}.csv"
    summary_file = output_dir / f"summary_{timestamp}.json"

    save_request_results(results, request_file)
    save_metrics(metrics, metrics_file)

    with open(
        summary_file,
        "w",
        encoding="utf-8"
    ) as file:

        json.dump(
            summary,
            file,
            indent=4,
            ensure_ascii=False
        )

    print("\n========== RESULTADOS ==========")

    for key, value in summary.items():
        print(f"{key}: {value}")

    print("\nArchivos generados:")
    print(request_file)
    print(metrics_file)
    print(summary_file)


if __name__ == "__main__":
    asyncio.run(main())