# Brainstorming Session Results

**Session Date:** Friday, 26 December 2025
**Topic:** FRAML (Fraud + AML) Bridge System
**Facilitator:** Maeve (Game Development Analyst)
**Participant:** User

## Executive Summary

**Session Goal:** To ideate a realistic, implementable system that bridges the gap between high-speed Fraud detection (sub-second) and methodical AML investigation (days), aiming to reduce SAR filing time to minutes.

**Techniques Used:**
1.  **First Principles Thinking:** Deconstructed the "days-long" process into its atomic time-sinks.
2.  **Reverse Engineering:** Worked backward from a successful "5-minute SAR" to determine necessary system states.
3.  **Pre-Mortem:** Identified the critical failure modes of the proposed solution.

**Key Findings:**
The group identified that the latency in AML is driven by three interconnected factors: **False Positives**, **Disparate Data Systems**, and **Manual Narrative Writing**. The proposed solution is a **Context-Aware Entity System** that unifies data upstream, uses contextual logic to filter false positives, and uses Generative AI to draft narratives, effectively moving the "investigation" to the instant of the transaction.

---

## Technique 1: First Principles Thinking

**Objective:** Identify the fundamental "time sinks" in the current AML process.

**Ideas Generated:**
*   **The Three Enemies:**
    1.  **Numerous False Positives:** Reviewing 99 good transactions to find 1 bad one.
    2.  **Cross-Referencing Disparate Systems:** Analysts manually tab-switching between CRM, Logs, and Sanctions lists.
    3.  **Writing the Narrative:** Manually composing the "Who, What, Where, Why" story for FinCEN.

**Insights:**
*   These are not separate problems but symptoms of a single root cause: **Lack of Unified Context**.
*   Because the data is fragmented, the "False Positive" check is dumb (rule-based vs. context-based).
*   Because the data is fragmented, the analyst must manually stitch it together (Cross-Referencing).
*   Because the data is fragmented, the narrative must be written from scratch rather than auto-compiled.

---

## Technique 2: Reverse Engineering (The "5-Minute SAR")

**Objective:** Define the system state required to file a SAR in 5 minutes.

**The "Happy Path" Workflow:**
1.  **T-5 Min (Trigger):** Transaction occurs. System queries a **Unified Entity Graph** (not 5 separate DBs).
2.  **T-4 Min (Analysis):** System checks **Context**, not just Rules.
    *   *Logic:* "Does this match the entity's history?" (Behavioral Profiling).
    *   *Result:* Drastic reduction in False Positives. High-risk items are flagged with *reasons*, not just codes.
3.  **T-2 Min (Drafting):** System **Auto-Generates the Narrative**.
    *   Uses the structured data (Who, Amount, Benificiary, Risk Reason) to fill a SAR template.
    *   "On [Date], Customer X sent $Y to Z. This is suspicious because..."
4.  **T-0 Min (Filing):** Human analyst reviews the pre-written draft, validates facts, and clicks "Approve."

---

## Technique 3: Pre-Mortem (Risk Assessment)

**Objective:** Identify why this system might fail in the real world.

**Critical Risks Identified (The "All 3" Scenario):**
1.  **The "Black Box" Problem:** Regulators reject the system because the "Contextual AI" decision-making is opaque. *Requirement: High Explainability (XAI).*
2.  **Data Garbage In/Garbage Out:** The Unified Graph fails because source data (legacy banks) is too dirty. *Requirement: Robust ETL & Data Cleaning Pipelines.*
3.  **Alert Fatigue 2.0:** The model is over-sensitive to "new behavior" (e.g., buying coffee in a new city), creating a new class of false positives. *Requirement: Continuous Feedback Loops & Tuning.*

---

## Idea Categorization

### Immediate Opportunities (The MVP)
*   **Unified Data View:** Build a dashboard that pulls CRM + Txn + Sanctions into one view (solving "Tab Switching").
*   **Template-Based Narratives:** Use simple logic to pre-fill SAR templates with known facts (solving "Blank Page Syndrome").

### Future Innovations (The Core FRAML System)
*   **Behavioral Risk Scoring:** Moving from static rules (>$10k) to dynamic profiling (Deviation from Norm).
*   **GenAI Narrative Writer:** LLMs that write human-readable SAR narratives from structured risk data.

### Critical Dependencies
*   **Explainable AI (XAI):** The system MUST be able to output "I flagged this because..." in plain English for regulators.
*   **Data Sanitation:** The system is only as fast as its data is clean.

---

## Action Plan

1.  **Create Project Brief:** Formalize the "Context-Aware FRAML" concept into a Game Brief (System Spec).
2.  **Define Architecture:** Sketch the "Unified Entity Graph" data structure.
3.  **Risk Mitigation Strategy:** detailed plan for Explainability and Data Quality in the brief.

**Next Step:** Proceed to `*create-game-brief`.
