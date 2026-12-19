from typing import Any

from fastapi import APIRouter
from pydantic import BaseModel, Field

from app.services.assist import store
from app.services.assist import similar, suggest, summarize
from app.services.ollama_client import OllamaClient

router = APIRouter()
ollama = OllamaClient()


class TicketPayload(BaseModel):
    ticketId: int | None = None
    ticketNumber: str | None = None
    subject: str
    description: str
    category: str | None = None
    priority: str | None = None
    organizationId: int | None = None


class IndexDocument(BaseModel):
    id: str
    type: str
    title: str
    content: str
    ticketId: int | None = None
    ticketNumber: str | None = None


class IndexPayload(BaseModel):
    organizationId: int
    documents: list[IndexDocument] = Field(default_factory=list)


@router.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "ok",
        "service": "resolveiq-ai",
        "ollama": ollama.available(),
    }


@router.post("/index")
def index_documents(payload: IndexPayload) -> dict[str, Any]:
    documents = [document.model_dump() for document in payload.documents]
    result = store.reindex(payload.organizationId, documents)
    return {"status": "ok", **result}


@router.post("/summarize")
def summarize_ticket(payload: TicketPayload) -> dict[str, Any]:
    return summarize(payload.model_dump())


@router.post("/suggest")
def suggest_solution(payload: TicketPayload) -> dict[str, Any]:
    return suggest(payload.model_dump())


@router.post("/similar")
def similar_tickets(payload: TicketPayload) -> dict[str, Any]:
    return similar(payload.model_dump())
