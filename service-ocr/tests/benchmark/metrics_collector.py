import time
import threading
import psutil


class MetricsCollector:

    def __init__(self, target_pid: int, interval: float = 0.5):

        self.interval = interval
        self.process = psutil.Process(target_pid)

        self.running = False
        self.thread = None

        self.cpu_values = []
        self.ram_values = []
        self.samples = []

        self.cpu_max = 0.0
        self.ram_max_mb = 0.0

        # Inicializar los contadores de CPU.
        self._get_process_tree()
        for process in self._get_process_tree():
            try:
                process.cpu_percent(interval=None)
            except psutil.Error:
                pass

    def _get_process_tree(self):

        processes = [self.process]

        try:
            processes.extend(
                self.process.children(recursive=True)
            )
        except psutil.Error:
            pass

        return processes

    def _collect(self):

        while self.running:

            try:
                processes = self._get_process_tree()

                total_cpu = 0.0
                total_memory = 0

                for process in processes:

                    try:
                        total_cpu += process.cpu_percent(
                            interval=None
                        )

                        total_memory += process.memory_info().rss

                    except psutil.Error:
                        continue

                ram_mb = total_memory / (1024 * 1024)

                self.cpu_values.append(total_cpu)
                self.ram_values.append(ram_mb)

                self.cpu_max = max(
                    self.cpu_max,
                    total_cpu
                )

                self.ram_max_mb = max(
                    self.ram_max_mb,
                    ram_mb
                )

                self.samples.append({
                    "timestamp": time.time(),
                    "cpu_percent": total_cpu,
                    "ram_mb": ram_mb
                })

            except psutil.Error:
                pass

            time.sleep(self.interval)

    def start(self):

        if self.running:
            return

        self.running = True

        self.thread = threading.Thread(
            target=self._collect,
            daemon=True
        )

        self.thread.start()

    def stop(self):

        self.running = False

        if self.thread:
            self.thread.join()

    def get_summary(self):

        return {
            "cpu_avg_percent": (
                sum(self.cpu_values) / len(self.cpu_values)
                if self.cpu_values else 0
            ),
            "cpu_max_percent": self.cpu_max,
            "ram_avg_mb": (
                sum(self.ram_values) / len(self.ram_values)
                if self.ram_values else 0
            ),
            "ram_max_mb": self.ram_max_mb,
            "samples": self.samples
        }