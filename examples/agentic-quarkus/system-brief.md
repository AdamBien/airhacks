## System
- name: `agentic`
- mission: let a developer watch a single agent turn a question into an answer by choosing among the tools the system offers
- vision: a developer who has studied the example sees nothing mysterious in an agent: a loop, a model and ordinary functions

## Actors
- primary: a developer — studies the example to understand how an agent works with tools, by asking a question and following every step to the answer
- external: a language model — relied on to decide which tool the agent uses next and to word the answer

## Capabilities
1. `tools` — new — a developer sees what the system is able to do on the agent's behalf; the system offers a few self-contained tools without business meaning that only compute or look up. _(first: small, stable and checkable on their own; the agent has something real to use from its first day)_
2. `agent` — new — a developer asks a question and follows how it becomes an answer; the system lets the agent choose tools until it can answer and makes each step visible.

## Interactions
- `agent` relies on `tools` for the tools on offer and for what each returns
- `agent` relies on the language model for the choice of the next tool and for the answer

## Language
- Agent — the part of the system that works on one question, step by step, until it has an answer; owned by `agent`
- Tool — one self-contained thing the system can do on the agent's behalf, which computes or looks something up and changes nothing; owned by `tools`
- Question — what a developer asks in plain language; each one stands alone; owned by `agent`
- Answer — what the developer gets back for one question; owned by `agent`
- Step — one tool the agent chose for a question, together with what came back; owned by `agent`

## Invariants
- the agent acts only through the tools the system offers; it can do nothing else on the developer's behalf

## Success measures
- a developer can follow one question from start to answer and see each tool the agent chose and what came back

## Out of scope
- remembering past questions — each question stands alone; no conversation continues across questions
- several cooperating agents — exactly one agent, no delegation
- tools that change anything — tools only compute or look up; nothing has a lasting effect or needs approval
- answering from documents — the agent knows only what its tools return
- serving end users — the answers are secondary; the example exists for the developer who studies it

## Decisions
- record: two capabilities, `agent` and `tools` _(rejected: a single `agent` owning its tools; `agent` plus one capability per tool domain)_
- record: the tools are trivial and carry no business meaning _(rejected: exposing the `flightplanner` domain of workshops, flights and trips; wrapping the existing greetings)_
- record: the developer who studies the example is the only primary actor _(rejected: a user who wants the answers; both as separate actors)_
- record: the language model is the only external system and only `agent` relies on it _(rejected: further external systems)_
- record: `tools` is built first _(rejected: `agent` first to show the loop early)_
- record: every feature is implemented the "Quarkus way", with the mechanisms Quarkus itself provides and recommends for it _(rejected: hand-built equivalents where Quarkus already offers one)_

## Open issues
- do the template's greetings stay in the example or are they removed once `tools` and `agent` exist?

---

## Hand-off, in build order

```
/capability-brief "tools — new — a developer sees what the system is able to do on the agent's behalf; the system offers a few self-contained tools without business meaning that only compute or look up"
/capability-brief "agent — new — a developer asks a question and follows how it becomes an answer; the system lets the agent choose tools until it can answer and makes each step visible"
/sbce new
```

Read and sign off the brief between the capability briefs and `/sbce new`; that pause is where the carving is confirmed before it becomes packages.

## Notes for `/capability-brief tools`
- Which tools exactly is undecided; "current time" and "a calculation" were examples offered in the interview, not choices.
- Plain Java methods were named as the way tools are provided, exposed the "Quarkus way". That is a stack note for the stack skill, not part of the capability brief.

## Notes for `/capability-brief agent`
- The loop was called "simplistic"; what that excludes inside the agent is still to ask.
- "The loop always ends" and "a tool failure is visible" were offered as rules across both capabilities and not selected. Ask whether they hold as rules of `agent` alone.
- How a step is made visible to the developer is undecided.
- Quarkus and langchain4j are the stated stack choices, and the agent loop is to be implemented the "Quarkus way" rather than hand-built. langchain4j is a new dependency and needs approval before it goes into `service/pom.xml`.
