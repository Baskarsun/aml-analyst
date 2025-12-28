# FRAML Bridge System: Project Brief

**Version:** 1.0
**Status:** Finalized
**Target Engine:** Godot 4.x (C#)

---

## 1. Game Vision (System Vision)

### Core Concept
A high-fidelity simulation of a next-generation Financial Crime compliance platform that unifies Fraud and AML. The system bridges the gap between sub-second fraud detection and days-long AML investigation by utilizing a context-aware entity graph and generative AI to enable Suspicious Activity Report (SAR) filings in minutes.

### Elevator Pitch
**"The first 'Real-Time AML' system that turns days of investigation into minutes of verification through unified data context and automated narrative generation."**

### Vision Statement
To revolutionize financial crime fighting by empowering analysts with a system that thinks as fast as the criminals do, eliminating administrative fatigue and focusing human intelligence on true risk.

---

## 2. Target Market

### Primary Audience
*   **Demographics:** Compliance Officers, AML Analysts, Fraud Investigators, and Fintech CTOs.
*   **Psychographics:** Detail-oriented, frustrated by legacy "swivel-chair" workflows, risk-averse but tech-curious.
*   **Gaming Preferences:** High-logic, "Deep Sim" or "Tycoon" style interfaces where efficiency is the primary metric.

### Market Context
*   **Genre:** Financial Simulation / Enterprise SaaS Prototype.
*   **Platform Strategy:** Web (Accessibility) and Desktop (Performance).
*   **Competitive Positioning:** Differentiation through **Velocity and Cognitive Load reduction**. Unlike legacy reactive databases, this is a **Proactive & Generative** system.

---

## 3. Game Fundamentals

### Core Gameplay Pillars
1.  **Unified Entity Context** - No data is orphaned; every transaction is viewed through a 360° entity profile.
2.  **Context-Driven Suppression** - Kill false positives by validating anomalies against historical behavioral patterns before human review.
3.  **Human-in-the-Loop Automation** - AI drafts the "story," but humans maintain final legal and regulatory accountability.

### Primary Mechanics
*   **The Unified Graph:** A real-time data layer merging CRM, Transaction, and Watchlist data.
*   **The Behavioral Sandbox:** A sub-second simulation testing "Is this normal for this user?"
*   **The Narrative Engine:** An LLM-driven module converting structured risk flags into legal-grade SAR narratives.

### Player Experience Goals
*   **Primary Experience:** **Flow State.** The analyst moves from being a "Data Janitor" to a "Strategic Pilot."
*   **Engagement Pattern:** Analysts clear high-priority, pre-drafted alert batches with high confidence and speed.

---

## 4. Scope and Constraints

### Project Scope
*   **Feature Complexity:** Complex (Real-time data, Entity Resolution, GenAI).
*   **Content Volume:** MVP focuses on 3 workflows: Onboarding, Real-time Monitoring, and SAR Drafting.
*   **Scope Comparison:** Similar to legacy systems (Actimize) but with the UI/UX of modern fintech (Unit21/Sardine).

### Technical Constraints
*   **Engine:** Godot 4.x (C#).
*   **Performance Target:** Sub-second behavioral checks; <5 second entity resolution.
*   **Integration:** Secure API bridge for LLM narrative generation.

### Resource Constraints
*   **Timeline:** 6-month Proof of Concept (POC).
*   **Team:** Lead Dev (Godot/C#), Data Scientist (Risk), Compliance SME.

---

## 5. Reference Framework

### Inspiration Systems
1.  **Unit21 / Sardine.ai:** Gold standard for modern, developer-centric compliance UI/UX.
2.  **Palantir Foundry:** Inspiration for the Unified Entity Graph architecture.
3.  **TurboTax:** Inspiration for the "Guided Wizard" user journey for complex filing.

### Competitive Analysis
*   **Direct Competitors:** Actimize, Oracle, Nice.
*   **Differentiation:** We turn a 40-hour investigation week into a 40-minute verification queue.

---

## 6. Content Framework

### Overall Flow
**Hub & Spoke.** A central Alert Queue (Hub) leading into specialized Investigation Workspaces (Spokes).

### Progression Model
1. Ingestion -> 2. Contextual Enrichment -> 3. Risk Scoping -> 4. Draft Generation -> 5. Review & Submit.

---

## 7. Art and Audio Direction

### Visual Style
*   **Aesthetic:** "Modern Fintech Professional." Bloomberg Terminal meets Stripe Dashboard.
*   **Technical Approach:** Godot 2D UI with Procedural Entity Graphs.
*   **Color Strategy:** Tactical use of color (Greyscale/Neutral with High-Action Neons).

### Audio Direction
*   **Sound Design:** "Information Haptic." Subtle audio cues for data syncs and filing confirmations.

---

## 8. Risk Assessment

| Risk | Probability | Impact | Mitigation Strategy |
| :--- | :--- | :--- | :--- |
| **Data Quality (GIGO)** | High | High | Robust Normalization Layer for legacy data cleaning. |
| **Black Box (Regulatory)**| High | Critical | **Explainable AI (XAI)** reasoning traces for every decision. |
| **System Latency** | Med | Med | Incremental Graph updates and localized C# caching. |
| **Incumbent Lock-in** | High | Med | "Sit-on-top" API connectors to avoid rip-and-replace. |

---

## 9. Success Criteria

### System Metrics
*   **Time-to-File:** >90% of SARs drafted and filed in **<10 minutes**.
*   **Narrative Accuracy:** >80% narratives require zero/minor edits.
*   **False Positive Reduction:** **>50% reduction** vs. legacy baselines.

### Development Metrics
*   **Regulatory Alignment:** Passes mock audit for explainability and data lineage.
*   **System Stability:** Zero critical crashes during peak stress-tests.
