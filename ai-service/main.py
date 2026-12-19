from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from app.routes.ai import router

app = FastAPI(title="ResolveIQ AI Service", version="1.0.0")
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:8080", "http://localhost:5173"],
    allow_methods=["*"],
    allow_headers=["*"],
)
app.include_router(router, prefix="/ai")


@app.get("/")
def root() -> dict[str, str]:
    return {"service": "resolveiq-ai", "status": "ok"}
