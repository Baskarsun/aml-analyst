# FRAML Bridge System (POC)

**Fraud + AML Unified Investigation Platform**

This system bridges the gap between real-time Fraud detection and retrospective AML investigation using a **Unified Entity Graph** and **Generative AI**.

## 🚀 Quick Start

### 1. Prerequisites
Ensure you have the following installed:
*   **Java 17+** (`java -version`)
*   **Node.js 18+** (`node -v`)
*   **Docker Desktop** (for PostgreSQL and Neo4j)
*   **Gradle** (if the `gradlew` wrapper is missing)

### 2. Infrastructure Setup
Start the databases (PostgreSQL and Neo4j) using Docker Compose.

```bash
npm run infra:up
```
*Wait for containers to be healthy (approx. 30 seconds).*

### 3. Backend (API)
Start the Spring Boot backend.
*Note: If `gradlew` is missing, use the global `gradle` command.*

```bash
# Option A: Using Wrapper (if available)
./gradlew :apps:api:bootRun

# Option B: Using Global Gradle
gradle :apps:api:bootRun
```
The API will start at `http://localhost:8080`.
*   Swagger UI: `http://localhost:8080/swagger-ui.html` (if enabled)
*   Health Check: `http://localhost:8080/actuator/health`

### 4. Frontend (Web)
Start the React application.

```bash
npm install
npm run dev:web
```
The Web App will start at `http://localhost:5173`.

---

## 🛠 Project Structure

*   `apps/api`: Spring Boot Backend (Java 17).
*   `apps/web`: React Frontend (Vite, TypeScript, Material UI).
*   `infrastructure`: Docker Compose configuration.
*   `docs`: Project documentation and User Stories.

## 🧪 Testing

*   **Backend:** `gradle :apps:api:test`
*   **Frontend:** `npm run test -w web`

## 🔑 Key Features (POC)

1.  **Ingestion:** Real-time transaction ingestion via `POST /api/v1/transactions`.
2.  **Risk Engine:** Rule-based scoring (Velocity, Amount Deviation) + Suppression logic.
3.  **Graph Workspace:** Interactive React Flow visualization of entity networks.
4.  **Narrative Engine:** GenAI-powered SAR drafting and submission.
