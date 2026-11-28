"""ASGI entry point: `uvicorn prdgen.main:app`."""

from prdgen.adapters.api.app import create_app

app = create_app()
