# Family Tree SaaS

Production-oriented monorepo for building and sharing **relationship-based** family trees (graph model, not fixed mother/father columns).

## Architecture

- **Backend** (`backend/`): Spring Boot 3.4, Java 17, Spring Data JPA, Spring Security (JWT), Bean Validation, global `ProblemDetail` error handling, service layer, DTOs only on the wire.
- **Frontend** (`frontend/`): React 18 + Vite 6, responsive layout, React Router, Axios, **React Flow** (`@xyflow/react`) for visualization.
- **Database**: PostgreSQL. Hibernate `ddl-auto=update` for schema evolution in dev/demo (use Flyway/Liquibase for strict production migrations).
- **AI**: Spring AI OpenAI integration with **heuristic genealogy analysis always on**; LLM narrative is optional and off by default so the API starts without keys.

```text
[ React SPA ] --/api--> [ Spring Boot ] --JDBC--> [ PostgreSQL ]
                              |
                       Spring AI (optional)
```

### Domain model (graph)

- **PARENT**: `person1` = parent, `person2` = child (supports half-siblings, multiple parents).
- **MARRIAGE**: partnership; `active`, `startDate`, `endDate` support divorce and remarriage (including remarriage to the same person via separate rows).
- **Tree sharing**: `FamilyTree.treeShareKey` for anonymous read-only tree links; **ShareKey** per person; **TreeAccess** grants registered users `VIEW` or `EDIT`.
- **Privacy**: `Person.contact` is only returned to tree **owner** or users with **EDIT** on that tree.

## Run locally

### Prerequisites

- JDK 17+, Maven 3.9+
- Node 20+ (tested with 22)
- PostgreSQL 16+ (or use Docker Compose)

### Database

Create database and user (names match `application.yml` defaults):

```sql
CREATE USER familytree WITH PASSWORD 'familytree';
CREATE DATABASE familytree OWNER familytree;
```

### Backend

```bash
cd backend
mvn spring-boot:run
```

Optional **demo seed** (user + sample tree):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Demo login: `demo@familytree.local` / `demo-demo`.

### AI narrative (optional)

Heuristic genealogy insights always run. The **LLM narrative** requires a working Spring AI OpenAI setup (set `OPENAI_API_KEY` and ensure your Spring AI version can start with that configuration). If `ChatClient` is not available at runtime, the API still returns structured heuristics and a short message in `aiNarrative`.

If your Spring AI build fails to start without a key, run with profile **`noai`** (see `backend/src/main/resources/application-noai.yml`) and adjust the excluded class name to match your Spring AI version, or provide an API key only in trusted environments.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` to `http://localhost:8080`.

### Docker Compose

From repo root:

```bash
docker compose up --build
```

- UI: `http://localhost:3000`
- API: `http://localhost:8080`
- Postgres: `localhost:5432` (user/db/password `familytree`)

Compose activates profile `demo` (seed user + sample tree).

## REST API (summary)

| Method | Path | Notes |
|--------|------|--------|
| POST | `/api/auth/register` | JSON `{ "email", "password" }` |
| POST | `/api/auth/login` | Returns JWT `Bearer` token |
| POST | `/api/trees` | Create tree `{ "name", "isPublic" }` |
| GET | `/api/trees` | Trees you own, are invited to, or are public |
| GET | `/api/trees/{id}` | Persons (summaries) + relationships |
| GET | `/api/trees/share/{uuid}` | Anonymous read-only tree (requires `treeShareKey`) |
| POST | `/api/trees/{id}/ai/insights` | Heuristics + optional AI narrative; body `{ "compareTreeId": null }` optional |
| POST | `/api/persons` | Create person |
| GET/PUT/DELETE | `/api/persons/{uuid}` | Person CRUD |
| POST | `/api/relationships` | Create edge |
| GET | `/api/relationships/{personId}` | All edges touching person |
| POST | `/api/share` | `TREE_LINK` \| `PERSON_KEY` \| `GRANT_USER` |
| GET | `/api/share/{uuid}` | Person shared via **ShareKey** |

### Example: login and create a tree

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"your-password"}' | jq -r .token)

curl -s -X POST http://localhost:8080/api/trees \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"My lineage","isPublic":false}'
```

### Example: parent edge

```bash
curl -s -X POST http://localhost:8080/api/relationships \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "type":"PARENT",
    "person1Id":"<parent-uuid>",
    "person2Id":"<child-uuid>",
    "active":true
  }'
```

### Example: tree share link

```bash
curl -s -X POST http://localhost:8080/api/share \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"action":"TREE_LINK","treeId":1}'
```

Use `key` from the response in `/api/trees/share/{key}` or open `/public/tree/{key}` in the SPA.

## Performance notes

- Avoid `open-in-view`; services use explicit fetch joins where needed (`PersonRepository#findByIdFetched`).
- Add DB indexes on `relationships(person1_id)`, `relationships(person2_id)`, `persons(tree_id)` for large trees (Flyway migration).
- Graph layout in the UI is heuristic; for very large trees, switch to level-of-detail or server-side layout.

## License

Proprietary / internal use unless you attach a license.
