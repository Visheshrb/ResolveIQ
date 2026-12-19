from typing import Any

from app.prompts.templates import SOLUTION_PROMPT, SUMMARY_PROMPT
from app.rag.store import KnowledgeStore
from app.services.ollama_client import OllamaClient

store = KnowledgeStore()
ollama = OllamaClient()


def summarize(payload: dict[str, Any]) -> dict[str, Any]:
    prompt = SUMMARY_PROMPT.format(
        subject=payload.get("subject", ""),
        category=payload.get("category", ""),
        priority=payload.get("priority", ""),
        description=payload.get("description", ""),
    )
    generated = ollama.generate(prompt)
    if generated:
        return {"summary": generated, "usedFallback": False}
    description = " ".join(str(payload.get("description", "")).split())
    if len(description) > 220:
        description = description[:217] + "..."
    return {
        "summary": f"{payload.get('subject', 'Ticket')} — {description}",
        "usedFallback": True,
    }


def similar(payload: dict[str, Any]) -> dict[str, Any]:
    query = f"{payload.get('subject', '')}\n{payload.get('description', '')}"
    matches = store.query(int(payload["organizationId"]), query, n_results=6)
    similar_tickets = []
    for match in matches:
        metadata = match.get("metadata") or {}
        if metadata.get("type") != "ticket":
            continue
        ticket_id = metadata.get("ticketId")
        similar_tickets.append(
            {
                "id": int(ticket_id) if str(ticket_id).isdigit() else None,
                "ticketNumber": metadata.get("ticketNumber"),
                "subject": metadata.get("title"),
                "resolution": _resolution_excerpt(match.get("document", "")),
                "score": match.get("score", 0),
            }
        )
    return {"similarTickets": similar_tickets[:4], "usedFallback": not ollama.available()}


def suggest(payload: dict[str, Any]) -> dict[str, Any]:
    summary_result = summarize(payload)
    query = f"{payload.get('subject', '')}\n{payload.get('description', '')}"
    matches = store.query(int(payload["organizationId"]), query, n_results=5)
    sources = []
    context_blocks = []
    for match in matches:
        metadata = match.get("metadata") or {}
        title = metadata.get("title") or "Retrieved document"
        excerpt = " ".join(str(match.get("document", "")).split())[:280]
        sources.append({"title": title, "excerpt": excerpt, "type": metadata.get("type") or "knowledge"})
        context_blocks.append(f"{title}\n{match.get('document', '')}")

    similar_result = similar(payload)
    context = "\n\n".join(context_blocks) if context_blocks else "No indexed knowledge was retrieved."
    prompt = SOLUTION_PROMPT.format(
        subject=payload.get("subject", ""),
        description=payload.get("description", ""),
        context=context,
    )
    generated = ollama.generate(prompt)
    used_fallback = generated is None
    if generated is None:
        if sources:
            generated = (
                "AI generation is unavailable, so these retrieved notes are the best current guidance:\n- "
                + "\n- ".join(source["title"] for source in sources[:3])
            )
        else:
            generated = "No similar knowledge was found. Ask the requester for error messages, device details, and recent changes."

    return {
        "summary": summary_result["summary"],
        "suggestion": generated,
        "similarTickets": similar_result["similarTickets"],
        "sources": sources,
        "usedFallback": used_fallback or summary_result["usedFallback"],
    }


def _resolution_excerpt(document: str) -> str:
    marker = "Resolution:"
    if marker in document:
        return document.split(marker, 1)[1].strip()[:400]
    return " ".join(document.split())[:280]
