# Assessment by mimo-2.6-flash

## Week 04 Requirements — Task 1
- Awarded: 5b out of 5b
- Commentary: The LangGraph network in main.py chains seven nodes (ingest, extract, refine, coverage, review, check_findings, render) with four LLM-invoking stages on three distinct models (gpt-4.1-nano, gpt-5-mini, gpt-4o-mini) and a genuine review-to-extract/refine feedback loop gated by an iteration limit. Strengths include copied-not-generated source evidence with Python-side substring validation, a deterministic structural checker that forces every candidate to be retained or blacklisted, and an enforced three-distinct-model CLI guard. The generated requirements.md satisfies every OS item (single document, REQ-0001–REQ-0045 IDs, sources and evidence-candidate tracing, paragraph-long descriptions, explained Must/Should/Could scale, glossary, per-document coverage notes, and a reasoned blacklist); all 5 ANS and all 9 OS requirements were met.

| SPEC | IS_MET | POINTS | COMMENTARY |
|---|---|---|---|
| ANS1. At least 3 agentic (LLM-invoking) nodes | Yes | 0.4 | |
| ANS2. At least 1 deterministic (non-AI) node | Yes | 0.4 | |
| ANS3. At least 1 feedback loop | Yes | 0.4 | |
| ANS4. At least 3 different LLM models | Yes | 0.4 | |
| ANS5. Implemented in Python's LangGraph framework | Yes | 0.4 | |
| OS1. Single structured document | Yes | 0.33 | |
| OS2. Unique identification of each requirement | Yes | 0.33 | |
| OS3. No (semantically) duplicate requirements | Yes | 0.33 | |
| OS4. Tracing - for each requirement, from which input documents was it derived? | Yes | 0.33 | |
| OS5. Each requirement should have a short descriptive name and a paragraph-long explanation | Yes | 0.33 | |
| OS6. Each requirement should have assigned its priority; priority scale should be explained in the document | Yes | 0.33 | |
| OS7. Consistency across requirements - consistent language and vocabulary, no semantically contradictive/conflicting requirements | Yes | 0.33 | |
| OS8. Completeness - Make sure not to ignore requirements from the input documents | Yes | 0.33 | |
| OS9. Blacklist - if an identified requirement is discarded because it is confiting, or nonsensical, it should also be recorded in separate section with explanation why it was discarded | Yes | 0.33 | |

### Evidence for each met requirement

<!-- For every met requirement, provide:
     **ANSx / OSx** - <file:line> — <symbol/function/field/prompt-line> — <one sentence explaining why this satisfies the requirement>
     Leave COMMENTARY blank in the table for met rows; only fill COMMENTARY for rows that are NOT met.
-->

- **ANS1** - main.py:321,463,486,630 — `Network.extract`, `Network.refine`, `Network.review`, `Network.check_findings` — four graph nodes call `self.ask(...)` (OpenAI structured completion) inside their handlers, exceeding the required three agentic nodes.
- **ANS2** - main.py:166,683 — `Network.ingest` (via `load_documents`) and `Network.render` — pure-Python nodes read the input directory and write the final markdown with no LLM call, satisfying the deterministic-node requirement.
- **ANS3** - main.py:678-681,739-740 — `Network.route` + `builder.add_conditional_edges("check_findings", ...)` — the review/findings result is routed back to `extract` or `refine` when issues remain (until `max_iterations`), forming an explicit feedback loop in the graph.
- **ANS4** - main.py:750-752,775-776 — `--extract-model`/`--refine-model`/`--review-model` defaults plus `len({extract, refine, review}) != 3` guard — the CLI defaults gpt-4.1-nano, gpt-5-mini, gpt-4o-mini are three different models and the program refuses to run otherwise.
- **ANS5** - main.py:16,730-742 — `from langgraph.graph import END, START, StateGraph` and `Network.graph()` — the workflow is built as a `StateGraph(State)` with `add_node`/`add_edge`/conditional edges and executed via `builder.compile().invoke(...)` (main.py:801).
- **OS1** - requirements.md:1-497 — single `requirements.md` — one structured SRS document contains generation info, priority scale, vocabulary, all requirements, blacklist, open questions, findings, and input-document list.
- **OS2** - main.py:697-699 — `render()` heading `### REQ-{index:04d} — {req['name']}` — every requirement gets a unique sequential ID (REQ-0001–REQ-0045 in requirements.md:35-438), and blacklist items get BL- IDs (main.py:708).
- **OS3** - main.py:206-209,469-477 — `structural_issues` duplicate-name check and refine prompt "Merge semantic duplicates, retaining ALL supporting candidate IDs" — duplicates are detected deterministically and merged by the refine node with all supporting candidate IDs retained.
- **OS4** - main.py:698-702 — `render()` emits `**Sources:**` (document paths) and `**Evidence candidates:**` (C-IDs) per requirement — each requirement in requirements.md (e.g., lines 41-42) traces to its originating input documents and verbatim evidence candidates.
- **OS5** - main.py:699-700,471-474 — heading with short name and refine prompt requiring "a short name and a substantive paragraph" — every REQ entry (e.g., requirements.md:35-39) has a descriptive title plus a paragraph-long `shall`-style explanation.
- **OS6** - main.py:22-24,693-694 — `PRIORITIES` definitions rendered under `## Priority scale` — each requirement carries `**Priority:** Must/Should/Could` with a priority reason (requirements.md:9-13, 37), and the scale itself is explained in the document.
- **OS7** - main.py:475-476,495,513-514 — refine prompt "Normalize vocabulary and explain it in the glossary", reviewer instructed to check "consistent terms and no conflicts" — the output ships a `## Vocabulary` glossary (requirements.md:15-31), consistent "shall" phrasing, and conflict-resolution rules in the refine prompt.
- **OS8** - main.py:210-212,519-527,586-590 — `structural_issues` reports uncovered candidates, reviewer must return `extraction_requests` for missed requirements, and `coverage()` repairs unassigned candidate IDs — completeness is enforced programmatically and all 20 corpus documents appear as sources in requirements.md:473-494 (spot-checked: card-swipe login, uncataloged material, shelf-space percentages, auto-revert, aged debt all present).
- **OS9** - main.py:703-710,477-478 — `render()` emits a `## Blacklist — discarded requirements` section and the refine prompt requires explaining "excluded conflicting or nonsensical candidates in blacklist with candidate IDs" — requirements.md:440-454 records BL-0001 (conflicting purge/deletion candidates) and BL-0002 (out-of-scope editorial notes) each with reasons, sources, and evidence candidates.
