from typing import Any

import chromadb
from chromadb.config import Settings

from app.config import CHROMA_DIR
from app.services.ollama_client import OllamaClient


class KnowledgeStore:
    def __init__(self) -> None:
        CHROMA_DIR.mkdir(parents=True, exist_ok=True)
        self.client = chromadb.PersistentClient(
            path=str(CHROMA_DIR),
            settings=Settings(anonymized_telemetry=False),
        )
        self.ollama = OllamaClient()

    def _collection(self, organization_id: int):
        return self.client.get_or_create_collection(name=f"org_{organization_id}")

    def reindex(self, organization_id: int, documents: list[dict[str, Any]]) -> dict[str, Any]:
        name = f"org_{organization_id}"
        try:
            self.client.delete_collection(name)
        except Exception:
            pass
        collection = self._collection(organization_id)
        if not documents:
            return {"indexed": 0}

        ids: list[str] = []
        texts: list[str] = []
        metadatas: list[dict[str, Any]] = []
        embeddings: list[list[float]] = []

        for document in documents:
            text = f"{document.get('title', '')}\n{document.get('content', '')}".strip()
            embedding = self.ollama.embed(text[:4000])
            if embedding is None:
                continue
            ids.append(str(document["id"]))
            texts.append(text)
            embeddings.append(embedding)
            metadatas.append(
                {
                    "type": str(document.get("type") or "knowledge"),
                    "title": str(document.get("title") or ""),
                    "ticketId": str(document.get("ticketId") or ""),
                    "ticketNumber": str(document.get("ticketNumber") or ""),
                }
            )

        if ids:
            collection.add(ids=ids, documents=texts, metadatas=metadatas, embeddings=embeddings)
        return {"indexed": len(ids)}

    def query(self, organization_id: int, text: str, n_results: int = 5) -> list[dict[str, Any]]:
        collection = self._collection(organization_id)
        if collection.count() == 0:
            return []
        embedding = self.ollama.embed(text[:4000])
        if embedding is None:
            return []
        result = collection.query(query_embeddings=[embedding], n_results=min(n_results, collection.count()))
        matches: list[dict[str, Any]] = []
        ids = result.get("ids", [[]])[0]
        documents = result.get("documents", [[]])[0]
        metadatas = result.get("metadatas", [[]])[0]
        distances = result.get("distances", [[]])[0]
        for index, doc_id in enumerate(ids):
            distance = distances[index] if index < len(distances) else 1.0
            score = max(0.0, 1.0 - float(distance))
            metadata = metadatas[index] if index < len(metadatas) else {}
            matches.append(
                {
                    "id": doc_id,
                    "document": documents[index] if index < len(documents) else "",
                    "metadata": metadata or {},
                    "score": round(score, 4),
                }
            )
        return matches
