# FRAML Bridge System: Fullstack Architecture Document

**Version:** 1.0
**Date:** 2025-12-26
**Status:** Finalized
**Author:** Winston (Architect)

---

## 1. Introduction

This document outlines the complete full-stack architecture for the **FRAML Bridge System**, a next-generation Financial Crime compliance platform. It bridges the critical latency gap between real-time Fraud detection and retrospective AML investigation by utilizing a context-aware **Unified Entity Graph (Neo4j)** and **Generative AI** for automated SAR narrative drafting.

The architecture is designed to support a high-fidelity simulation environment utilizing a robust **Java Spring Boot** backend and **React** frontend. This unified approach ensures consistency across the technology stack and serves as the single source of truth for AI-driven development.

### 1.1 Starter Template or Existing Project
*   **Decision:** N/A - Greenfield project.
*   **Strategy:** Custom monorepo structure using **npm workspaces** to house the React frontend, Spring Boot backend, and shared type definitions.

### 1.2 Change Log
| Date | Version | Description | Author |
| :--- | :--- | :--- | :--- |
| 2025-12-26 | 1.0 | Initial Fullstack Architecture Draft | Winston (Architect) |

---

## 2. High Level Architecture

### 2.1 Technical Summary
The FRAML Bridge System follows an **Event-Driven Microservices** style, implemented as a modular monorepo for the POC phase. The backend is a **Java Spring Boot** application responsible for the core ingestion pipeline, entity resolution logic, and GenAI orchestration. The frontend is a **React (TypeScript)** application focused on high-density data visualization and interactive graph exploration via **React Flow**. The system utilizes a **Dual-Write persistence strategy**: **PostgreSQL** serves as the transactional System of Record (SoR), while **Neo4j** provides the high-performance entity relationship graph.

### 2.2 Platform and Infrastructure Choice
*   **Platform:** **AWS (Amazon Web Services)**
*   **Key Services:**
    *   **Amazon EKS (Kubernetes):** To host the Spring Boot services and React frontend.
    *   **Amazon RDS (PostgreSQL):** Managed relational database for transaction logs.
    *   **Neo4j AuraDB (Managed):** Managed graph layer.
    *   **Amazon Bedrock / OpenAI API:** For Generative AI narrative drafting.
    *   **Amazon MSK (Kafka):** For the real-time event ingestion stream.
*   **Deployment Regions:** `us-east-1` (Primary)

### 2.3 Repository Structure
*   **Structure:** **Monorepo**
*   **Monorepo Tool:** **npm workspaces**
*   **Package Organization:**
    *   `/apps/web`: React Frontend
    *   `/apps/api`: Spring Boot Backend
    *   `/packages/shared-types`: Shared TypeScript interfaces
    *   `/infrastructure`: Docker Compose and Kubernetes manifests

### 2.4 High Level Architecture Diagram
```mermaid
graph TD
    User([Compliance Analyst]) -->|HTTPS/WS| WebApp[React Frontend - MUI/React Flow]
    
    subgraph "Backend Services (Java Spring Boot)"
        API[API Gateway / Auth] --> Ingest[Ingestion Service]
        Ingest --> EntityRes[Entity Resolution Service]
        EntityRes --> Risk[Behavioral Risk Engine]
        Risk --> GenAI[Narrative Engine - LLM]
    end

    subgraph "Data Layer"
        Ingest -->|Write-Ahead| PG[(PostgreSQL - SoR)]
        EntityRes -->|Graph Sync| Neo4j[(Neo4j - Entity Graph)]
        Risk -->|Query| Neo4j
    end

    GenAI -->|External API| LLM[OpenAI / Bedrock]
    WebApp -->|REST API| API
```

### 2.5 Architectural Patterns
- **Event-Driven Ingestion:** Transactions are processed as immutable events.
- **Dual-Write / Polyglot Persistence:** Syncing Postgres and Neo4j for SoR and Relationship Analysis.
- **Human-in-the-Loop AI:** AI drafts narratives, Humans maintain final legal accountability.
- **BFF (Backend for Frontend):** Optimized API layer for graph visualization.

---

## 3. Tech Stack

| Category | Technology | Version | Purpose | Rationale |
| :--- | :--- | :--- | :--- | :--- |
| **Frontend Language** | TypeScript | 5.x | Type-safe UI development | Minimizes runtime errors. |
| **Frontend Framework** | React | 18.x (Vite) | Core UI Framework | Excellent library support for graphs. |
| **UI Component Library** | Material UI (MUI) | 6.x | Professional Fintech UI | "Bloomberg" aesthetic. |
| **Graph Visualization** | React Flow | 11.x | Interactive Entity Graph | Customizable node-link diagrams. |
| **State Management** | TanStack Query | 5.x | Server state/API caching | Efficient data fetching/sync. |
| **Backend Language** | Java | 21 (LTS) | Core Business Logic | Multi-threaded performance. |
| **Backend Framework** | Spring Boot | 3.3+ | Application Framework | Mature enterprise ecosystem. |
| **Graph Database** | Neo4j | 5.x | Relationship Mapping | Sub-second network traversal. |
| **Relational Database**| PostgreSQL | 16.x | System of Record (SoR) | ACID compliance. |
| **API Style** | REST | OpenAPI 3.0 | Service Communication | Standardized documentation. |
| **Authentication** | Spring Security | 6.x | JWT / OAuth2 | Secure, industry-standard. |
| **Backend Testing** | Testcontainers | 1.x | Integration Testing | Real DB testing in CI. |
| **Frontend Testing** | Vitest | 1.x | Unit/Component Testing | Fast, Vite-native. |
| **IaC Tool** | AWS CDK | 2.x | Infrastructure as Code | TS-based infra definition. |
| **AI Integration** | LangChain4j | 0.3x | LLM Orchestration | Java-native LLM management. |

---

## 4. Data Models

### 4.1 Core Entities
*   **Entity:** (Node) Customers/Merchants. Attributes: `id`, `name`, `riskScore`, `tags`.
*   **Transaction:** (Edge/Row) Financial movement. Attributes: `id`, `senderId`, `receiverId`, `amount`, `timestamp`.
*   **Alert:** (Event) Risk flag. Attributes: `id`, `entityId`, `type`, `status`, `narrativePreview`.

### 4.2 TypeScript Interface (Shared)
```typescript
// packages/shared-types/src/index.ts
export interface Entity {
  id: string;
  name: string;
  riskScore: number;
  tags: string[];
}

export interface Transaction {
  id: string;
  fromEntityId: string;
  toEntityId: string;
  amount: number;
  timestamp: string;
}

export interface Alert {
  id: string;
  subjectId: string;
  reasonCode: string;
  status: 'OPEN' | 'INVESTIGATING' | 'SUPPRESSED' | 'SAR_FILED';
  suggestedNarrative?: string;
}
```

---

## 5. API Specification

### 5.1 Endpoints
*   `POST /api/v1/transactions`: Ingest new transaction. Returns `202 Accepted`.
*   `GET /api/v1/alerts`: Retrieve prioritized queue.
*   `GET /api/v1/entities/{id}/graph`: Retrieve React Flow formatted sub-graph.
*   `POST /api/v1/alerts/{id}/narrative`: Trigger GenAI drafting.

### 5.2 Authentication
*   **Mechanism:** JWT via Spring Security.
*   **Header:** `Authorization: Bearer <token>`

---

## 6. Components

### 6.1 Backend Services
1.  **Ingestion Service:** Non-blocking entry point (Spring WebFlux).
2.  **Entity Resolution Svc:** Neo4j/Postgres sync logic.
3.  **Behavioral Risk Engine:** Cypher-based scoring.
4.  **GenAI Narrative Engine:** LLM orchestration via LangChain4j.

### 6.2 Frontend Components
1.  **Alert Queue Manager:** MUI DataGrid triage view.
2.  **Graph Workspace:** React Flow interactive canvas.
3.  **SAR Wizard:** Side-by-side edit/review.

---

## 7. Core Workflows

### 7.1 Ingestion & Scoring
```mermaid
sequenceDiagram
    participant Source
    participant Ingest as Ingestion Svc
    participant DB as Postgres
    participant Graph as Graph Sync Svc
    participant Neo as Neo4j
    Source->>Ingest: POST /transactions
    Ingest->>DB: Save Raw Txn
    Ingest-->>Source: 202 Accepted
    Ingest->>Graph: Event: TxnCreated
    Graph->>Neo: MERGE Nodes/Edges
    Graph->>Neo: Run Risk Cypher
```

### 7.2 Investigation & SAR
```mermaid
sequenceDiagram
    participant Analyst
    participant App as React UI
    participant AI as Narrative Engine
    Analyst->>App: Clicks Alert
    App->>App: Load Graph (React Flow)
    Analyst->>App: Request Draft
    App->>AI: POST /narrative
    AI->>AI: Build Prompt (Graph Context)
    AI-->>App: Return Draft
    Analyst->>App: Submit SAR
```

---

## 8. Database Schema

### 8.1 PostgreSQL
*   `transactions` (id, source, target, amount, timestamp, metadata: JSONB)
*   `entities` (id, legal_name, type, status)
*   `alerts` (id, entity_id, risk_score, status, narrative_draft)

### 8.2 Neo4j
*   Nodes: `(:Entity)`, `(:Address)`, `(:Device)`
*   Edges: `[:SENT_MONEY]`, `[:HAS_ADDRESS]`, `[:USED_DEVICE]`

---

## 9. Frontend Architecture

*   **Structure:** Feature-based organization.
*   **State Management:** **TanStack Query** (Server state) + **Zustand** (UI state).
*   **Routing:** React Router DOM (Protected routes).

---

## 10. Backend Architecture

*   **Pattern:** Hexagonal / Modular Monolith.
*   **Data Access:** Spring Data JPA + Spring Data Neo4j.
*   **Performance:** Java 21 Virtual Threads (Loom).

---

## 11. Unified Project Structure

```plaintext
framl-bridge/
├── apps/
│   ├── web/                    # React
│   └── api/                    # Spring Boot
├── packages/
│   └── shared-types/           # Shared TS interfaces
├── infrastructure/
│   ├── docker-compose.yml      # Local dev
│   └── k8s/                    # EKS manifests
└── package.json                # npm workspaces
```

---

## 12. Development Workflow

*   `npm run infra:up`: Starts PG, Neo4j, Redis.
*   `npm run dev`: Starts FE and BE.
*   `npm run db:seed`: Populates simulation data.

---

## 13. Deployment Architecture

*   **Frontend:** S3 + CloudFront.
*   **Backend:** AWS EKS.
*   **Pipeline:** GitHub Actions.

---

## 14. Security and Performance

*   **Security:** HttpOnly Cookies for JWT, MFA for Analysts, Audit Logging.
*   **Performance:** Lazy loading Graph engine, Redis for frequency counters, Neo4j indexing.

---

## 15. Testing Strategy

*   **Pyramid:** 70% Unit, 25% Integration (Testcontainers), 5% E2E (Playwright).
*   **Backend:** JUnit 5 + Mockito + Testcontainers.
*   **Frontend:** Vitest + React Testing Library.

---

## 16. Coding Standards

*   **Rule:** Always import types from `packages/shared-types`.
*   **Rule:** AI Narrative logic must include `reason_code`.
*   **Naming:** PascalCase for Components, snake_case for DB tables.

---

## 17. Error Handling Strategy

*   **Standard:** `ApiError` format with correlation IDs.
*   **Resilience:** Fallback to `PENDING_GRAPH_SYNC` if Neo4j is down.

---

## 18. Monitoring

*   **Stack:** Prometheus, Grafana, OpenTelemetry, Sentry.
*   **Key Metric:** Time-to-File (Target < 10 mins).
