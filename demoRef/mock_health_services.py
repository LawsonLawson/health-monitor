#!/bin/python3
from threading import Event
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
import json

class HealthHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/health":
            response = json.dumps({"status": "UP"}).encode()

            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.send_header("Content-Length", str(len(response)))
            self.end_headers()
            self.wfile.write(response)
        else:
            self.send_error(404)

    def log_message(self, format, *args):
        print(f"[{self.server.server_port}] {format % args}")

services = [
    ("Authentication Service", 8081),
    ("Payment Service", 8082),
    ("Notification Service", 8083),
]

for name, port in services:
    server = ThreadingHTTPServer(("localhost", port), HealthHandler)
    Thread(target=server.serve_forever, daemon=True).start()
    print(f"{name} running at http://localhost:{port}/health")

print("\nAll mock services are running. Press Ctrl+C to stop.")

try:
    Event().wait()
except KeyboardInterrupt:
    print("\nShutting down mock services.")
