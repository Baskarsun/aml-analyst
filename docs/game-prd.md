# FRAML Bridge System: Product Requirements Document (PRD)

**Version:** 2.0
**Date:** 2025-12-26
**Author:** Maeve (Analyst)
**Status:** Approved

---

## 1. Goals and Background Context

### Goals
*   **Latency Reduction:** Reduce SAR filing time from days to <10 minutes per case.
*   **False Positive Reduction:** Achieve >50% reduction in false positives via context-aware suppression.
*   **Unified Visibility:** Provide a "Single Pane of Glass" view merging Fraud and AML data.
*   **Explainability:** Demonstrate Explainable AI (XAI) for every automated risk decision.

### Background Context
The FRAML Bridge System addresses the critical latency gap between real-time Fraud detection (sub-second) and retrospective AML investigation (days). Current legacy systems are fragmented, forcing analysts to manually cross-reference disparate databases ("swivel-chair compliance"). This system moves the investigation upstream to the moment of the transaction using a unified graph (Neo4j) and Generative AI, enabling proactive, risk-based compliance.

### Change Log
| Date | Version | Description | Author |
| :--- | :--- | :--- | :--- |
| 2025-12-26 | 1.0 | Initial Godot Draft | Maeve |
| 2025-12-26 | 2.0 | Architecture Pivot to React/Java | Maeve |

---

## 2. Requirements

### Functional Requirements (FR)
1.  **FR1 (Ingestion):** System must ingest simulated transaction streams (JSON) via REST API in real-time.
2.  **FR2 (Entity Resolution):** System must resolve incoming transactions to existing Entities in **Neo4j** based on ID or fuzzy matching.
3.  **FR3 (Behavioral Check):** System must compare transaction metadata against pre-calculated "Entity Norms" in <500ms.
4.  **FR4 (Suppression):** System must auto-close alerts if the Risk Score is below threshold and matches a "Safe Pattern."
5.  **FR5 (Narrative Generation):** System must generate a 3-paragraph SAR narrative using an LLM API for confirmed High Risk alerts.
6.  **FR6 (Review UI):** Analyst must be able to view the Entity Graph, edit the narrative, and file the SAR from a single screen.

### Non-Functional Requirements (NFR)
1.  **NFR1 (Performance):** Ingestion-to-Risk-Score latency must be <500ms.
2.  **NFR2 (Scalability):** System must support 10,000+ nodes in the Neo4j graph for the POC.
3.  **NFR3 (Explainability):** All risk scores must include a human-readable "Reason Code."
4.  **NFR4 (Usability):** UI must handle high-density data (100+ rows) without scroll lag.

---

## 3. Game UI/UX Design Goals

### UX Vision
**"Stripe meets Bloomberg."** A professional, high-density interface that empowers the analyst to be a "Strategic Pilot" rather than a data entry clerk.

### Interaction Paradigms
*   **Primary:** Mouse/Click for Graph navigation.
*   **Secondary:** Keyboard shortcuts for rapid Triage (Approve/Reject).

### Core Screens
1.  **Command Center (HUD):** Real-time feed of transactions and aggregate risk metrics.
2.  **Alert Queue:** Prioritized list of cases requiring review.
3.  **Entity Workspace:** Interactive **React Flow** graph visualization of the customer's network.
4.  **SAR Wizard:** Split-screen view (Narrative vs. Evidence).

### Target Platforms
*   **Web (Desktop Optimized):** Chrome/Edge/Firefox.

---

## 4. Technical Assumptions

### Stack Architecture
*   **Frontend:** **React** (TypeScript) with Material UI (MUI).
*   **Backend:** **Java** (Spring Boot) for core business logic.
*   **Database:**
    *   **PostgreSQL:** Structured transaction logs and user data.
    *   **Neo4j:** Entity relationships and graph traversal.
*   **Communication:** REST API.

### Testing Strategy
*   **Frontend:** Jest / React Testing Library.
*   **Backend:** JUnit / Mockito.

---

## 5. Epic List

*   **Epic 1: Foundation & Core Infrastructure**
    *   Setup React repo, Spring Boot scaffolding, Docker for Postgres/Neo4j.
*   **Epic 2: Data Ingestion & Entity Resolution**
    *   Ingest JSON streams, normalize to Postgres, and map nodes/edges in Neo4j.
*   **Epic 3: The Analyst Dashboard (UI Core)**
    *   Build the Command Center and Alert Queue in React.
*   **Epic 4: Risk Scoring & Suppression Logic**
    *   Implement Java logic to query Neo4j, calculate risk, and auto-update status.
*   **Epic 5: Graph Visualization & Investigation Workspace**
    *   Implement interactive Graph visualization using React libraries.
*   **Epic 6: Generative AI Narrative Engine**
    *   Integrate LLM API to auto-draft SARs and build the Review Wizard.

---

## 6. Epic Details (Sample)

### Epic 1: Foundation & Core Infrastructure
*   **Goal:** Establish the verified communication loop between React, Java, Postgres, and Neo4j.
*   **Stories:**
    *   1.1 Setup Monorepo structure.
    *   1.2 Configure Docker Compose (Postgres + Neo4j).
    *   1.3 Create "Health Check" API endpoint.
    *   1.4 Create React Status Page.

### Epic 2: Data Ingestion & Entity Resolution
*   **Goal:** Turn raw JSON events into a structured, queryable Graph.
*   **Stories:**
    *   2.1 Create Ingestion REST Endpoint (POST /transaction).
    *   2.2 Implement "Entity Resolution" Service (Match or Create Node).
    *   2.3 Implement "Transaction Linking" Service (Create Edges).
    *   2.4 Write Unit Tests for Graph Logic.

---

## 7. Next Steps

### Architect Prompt
"Using this PRD, design a Java Spring Boot architecture that handles high-throughput JSON ingestion and dual-writes to PostgreSQL and Neo4j. Define the Data Models for 'Entity', 'Transaction', and 'Alert'."
