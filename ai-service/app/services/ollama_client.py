import httpx

from app.config import OLLAMA_BASE_URL, OLLAMA_EMBED_MODEL, OLLAMA_MODEL


class OllamaClient:
    def __init__(self) -> None:
        self.base_url = OLLAMA_BASE_URL.rstrip("/")

    def available(self) -> bool:
        try:
            response = httpx.get(f"{self.base_url}/api/tags", timeout=3.0)
            return response.status_code == 200
        except Exception:
            return False

    def generate(self, prompt: str) -> str | None:
        try:
            response = httpx.post(
                f"{self.base_url}/api/generate",
                json={"model": OLLAMA_MODEL, "prompt": prompt, "stream": False},
                timeout=90.0,
            )
            response.raise_for_status()
            text = response.json().get("response", "").strip()
            return text or None
        except Exception:
            return None

    def embed(self, text: str) -> list[float] | None:
        try:
            response = httpx.post(
                f"{self.base_url}/api/embeddings",
                json={"model": OLLAMA_EMBED_MODEL, "prompt": text},
                timeout=30.0,
            )
            response.raise_for_status()
            embedding = response.json().get("embedding")
            return embedding if embedding else None
        except Exception:
            return None
