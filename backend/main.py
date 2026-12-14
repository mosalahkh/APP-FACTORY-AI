
from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="APP FACTORY AI API", version="0.1.0")

class HealthResponse(BaseModel):
    status: str
    service: str
    version: str

@app.get("/api/v1/health", response_model=HealthResponse)
def health():
    return HealthResponse(
        status="ok",
        service="app-factory-ai",
        version="0.1.0"
    )
