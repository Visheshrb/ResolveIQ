# ResolveIQ

AI-powered service desk for small companies. Employees raise tickets, agents resolve them, and admins manage the workspace. Generative AI summarizes tickets, suggests solutions from the knowledge base, and finds similar resolved cases.

## Stack

- Frontend: React + TypeScript + Tailwind CSS
- Backend: Java 21 + Spring Boot, Spring Security, JWT
- Database: PostgreSQL
- AI service: Python + FastAPI, Ollama, ChromaDB
- Real-time: Spring WebSocket + STOMP

## Passwords

PostgreSQL: user `resolveiq`, password `resolveiq`

Demo company: **Nimbus Labs**

| Person | Role | Email | Password |
| --- | --- | --- | --- |
| Maya Chen | Admin | zara.a@example.net | Admin@123 |
| Leo Martins | Agent | leo.m@example.net | Agent@123 |
| Priya Shah | Agent | hannah.h@example.com | Agent@123 |
| Arjun Patel | Employee | rachel.c@example.org | Employee@123 |
| Nina Brooks | Employee | raj.g@example.com | Employee@123 |

When an admin adds a new team member, the default temporary password is `Welcome@123`.

## Run locally

1. Start PostgreSQL:

```bash
docker compose up -d postgres
```

The database is published on `localhost:55432` to avoid clashing with a local PostgreSQL install. Schema is applied by Flyway on backend startup, and demo users are created by the backend seeder.

2. Start the backend:

```bash
cd backend
mvn spring-boot:run
```

3. Start the AI service (Ollama should already be running with `llama3.2` and `nomic-embed-text`):

```bash
cd ai-service
py -3.10 -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn main:app --port 8000
```

4. Start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173).

## AI behavior

- Ticket summarization uses the local Ollama model.
- Solution suggestions retrieve knowledge articles and resolved tickets from ChromaDB, then generate an answer.
- Similar ticket search uses the same embeddings.
- Agents review every AI suggestion before acting.

If Ollama is unavailable, ResolveIQ still returns a simple fallback summary and retrieval-based guidance.
