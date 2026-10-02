# Team Practices & Agreements

---

## 1. Team Decision-Making Framework

Our team established clear guidelines on how decisions are reached to maintain momentum, minimize friction, and respect individual viewpoints.

* **Technical Decisions:**  **Time-Boxing Approach**
  * When evaluating alternative approaches, tools, or libraries, we will research and discuss within a strictly defined time box (no longer than an hour and half). If consensus is not reached by the end of the time box, we vote on the final decision.
* **Non-Technical & General Decisions:** **Team Consensus**
  * Meeting times, task assignments, scope adjustments, and general UI/feature proposals are discussed until all members agree.

### Decision Matrix Summary

| Decision Category | Primary Method | Description / Protocol |
| :--- | :--- | :--- |
| **App Features & Scope** | Team Consensus | Discuss together to avoid scope creep; verify feature necessity against milestones. |
| **UI / UX Design** | Team Consensus / ADR | Documented using lightweight ADRs (e.g., *Illustrated Empty State* pattern). |
| **Repo Setup & Coding Standards** | Time-Boxing | Test thoroughly, enforce branching before merge to `main`. |
| **Meeting Times & Logistics** | Team Consensus | Coordinate around member academic schedules and quiet hours. |
| **Task Assignments & Workload** | Team Consensus | Aligned with individual availability and sprint role assignments. |
| **Conflict & Missed Deadlines** | Escalation / Dialogue | Raise issues early; adjust task distribution proactively. |

---

## 2. Team Roles & Role Rotation Plan

To ensure clear ownership and shared team management experience, team-level roles are distributed each sprint and rotated across milestones.

### Team Members
* Amarachukwu Kalu-Awa
* Dylan Massouras
* Louis-Félix Del-Castillo

### Role Definitions & Sprint Allocations

| Role | Purpose & Responsibilities | Assigned Member (Sprint 1) |
| :--- | :--- | :--- |
| **Team Lead** | Facilitates meetings, keeps the team aligned on sprint goals, and acts as the liaison to the instructor. | **Félix** |
| **Repo Manager** | Sets up and maintains version control, branch protection, pull requests, and CI/testing workflows. | **Amara** |
| **Workflow Tracker** | Monitors progress, tracks task boards/backlog, and ensures milestone deadlines are on schedule. | *This position will be rotated between all members every milestone* |
| **Documentation Lead** | Captures decisions, formats Architectural Decision Records (ADRs), and coordinates milestone reports. | **Dylan** |

### Role Rotation Plan
* The ``Workflow Tracker`` role will rotate at the end of each sprint/milestone retrospective.
* Before handoff, the outgoing role holder will transfer context and active branch/task states to incoming member.

---

## 3. Team Norms & Working Agreements

Our team adheres to the following agreements to stay accountable, foster psychological safety, and maintain high code quality:

1. **Branching & Code Hygiene:** Always work on dedicated feature branches. Code must be tested thoroughly and verified working before committing or merging to `main`.
2. **Clear Expectations & Early Escalation:** Define scope and acceptance criteria clearly before starting a task. Raise blockers and issues early to prevent unexpected delays.
3. **Respectful Communication & Feedback:** Personal attacks are strictly unacceptable. Constructive feedback is expected: help teammates improve their work whenever an opportunity is identified rather than remaining quiet.
4. **Knowledge Sharing & Code Walkthroughs:** Whenever code interfaces with another member's module, explain the implementation and logic to ensure team-wide comprehension.
5. **Scope Discipline:** Any proposed feature or technical addition must be discussed as a group before work begins to avoid scope creep.
6. **Communication Channels & Response Windows:** Primary communication happens on **Discord** (with Microsoft Teams or in-person syncs as fallbacks). Messages should receive a response within **6 hours**.
7. **Quiet Hours:** Strict quiet hours are observed between **11:00 PM and 6:00 AM**—no work pings or messages should be sent during this window.

---

## 4. Preliminary AI Usage Policy

* **Approved Use Cases:**
  * AI tools (e.g., LLMs, code assistants) may be utilized for code boilerplate generation, syntax reference, test case design, debugging assistance, and grammar/refinement of documentation.
* **Restrictions & Quality Control:**
  * Blind copy-pasting of AI-generated code without full comprehension is strictly prohibited. Every piece of AI-assisted code must be reviewed, understood, and validated by the author against team code standards.
* **Documentation Requirements:**
  * When AI tools contribute significantly to an architectural choice or a complex algorithm, note the prompt context and rationale in the relevant pull request or ADR.
* **Review & Evolution:**
  * This policy will be reviewed with the instructor and iterated upon during each retrospective as team workflows and tooling requirements mature.

---

## 5. Risk Assessment & Mitigation Plan

| Identified Risk | Likelihood (1–5) | Consequence (1–5) | Risk Score ($L \times C$) | Mitigation Strategy | Assigned Owner |
| :--- | :---: | :---: | :---: | :--- | :--- |
| **Scope Underestimation:** Project ends up being too small / lacking depth. | 2 | 3 | **6** | Consult early with instructor to evaluate scope expansion options if needed. | Amara |
| **Technical Bottlenecks:** Buggy API or critical feature failure. | 3 | 1 | **3** | Research alternative APIs and ensure backup libraries/mock datasets are ready. | Dylan |
| **Academic Workload:** Multiple external course deadlines clashing with project time. | 3 | 1 | **3** | Proactive sprint planning; complete project deliverables ahead of high-pressure exam/project weeks. | Whole Team |
| **Schedule Misalignment:** Overlapping commitments restrict co-working sessions. | 1 | 3 | **3** | Accept asynchronous workflow; communicate status transparently and utilize flexible working windows. | Félix |
| **Vision Discrepancies:** Diverging opinions on product look and functionality. | 1 | 2 | **2** | Frequent open discussions and design reviews to align on a shared vision. | Whole Team |

---

## 6. Commitment Statements

* **Amara:**
  > *"I commit to actively aligning our team with our project objectives, facilitating clear and timely communication, and monitoring project scope by consulting proactively with our instructor so that our deliverable fulfills all milestone criteria."*

* **Dylan:**
  > *"I commit to maintaining repository integrity, ensuring reliable architecture and dependency setups, thoroughly testing code before main integration, and researching backup options for key APIs to mitigate technical failure."*

* **Félix:**
  > *"I commit to tracking our task progression transparently, staying adaptable with my schedule to support asynchronous progress, and raising potential blockers as soon as they arise so our milestone delivery remains on track."*

---

## Appendix: Architectural & Design Decisions

*(Refer to ADR repository records for detailed architectural specifications.)*

* **ADR Example — Illustrated Empty State (Accepted: Sept 8, 2026):**
  * *Context:* Blank screens on empty lists cause user confusion.
  * *Decision:* Standardize on an illustrated empty state containing an icon/illustration, a clear state message (e.g., *"No items yet"*), an explanation, and an *"Add Item"* action button when applicable.
  * *Tradeoffs:* Minor visual overhead vs. enhanced polish and explicit call-to-actions.