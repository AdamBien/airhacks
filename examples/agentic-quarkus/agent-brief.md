## Story
As a developer, I want to ask a question in plain language and have the agent choose tools until it can answer, so that I can follow in the log how a question becomes an answer.

## Capability
- name: `agent`
- kind: new
- responsibility: answer one question by letting the agent choose among the tools on offer until it can answer, and write each step to the log as it happens
- operations: `ask-question`
- relies on: capability `tools` — the tools on offer and what each returns; external language model — the choice of the next tool and the wording of the answer
- entities: none

## Inputs
- question: free text; required; invalid when missing or blank; no length limit

## Acceptance criteria
### A question is answered with tools
- Given the tools are on offer and the language model is available
- When the developer asks a question a tool can help with
- Then the agent uses the tools the language model chooses, one step per tool used, until the language model gives an answer; each step is written to the log as it happens with the name of the tool, the inputs the agent gave, and what came back; the developer gets back the answer as plain text in the language model's words and nothing else

### A question no tool helps with
- When the developer asks a question none of the tools helps with
- Then the agent answers directly in the language model's own words without taking a step; the log shows that no tool was used

### A tool rejects what the agent gave it
- When a tool rejects the inputs the agent gave it
- Then the rejection is written to the log as that step's outcome, the agent learns of it and carries on: it may try again or answer

### The maximum number of steps is reached
- When the agent has taken 10 steps for one question and still has no answer
- Then the agent stops and the developer gets a plain statement that no answer was reached; the statement carries no steps, they are in the log

### The language model is unavailable
- When the language model is unavailable, at the start or after some steps
- Then the system reports that the question cannot be answered right now; the report carries no steps, the ones already taken are in the log; nothing is kept

### The same question is asked again
- When the developer asks a question they asked before
- Then it is answered anew, as if asked for the first time

## Lifecycle
- none

## Out of scope
- returning the steps with the answer — steps are visible in the log only
- looking up the steps of a past question — nothing is kept per question
- developer steering — the developer cannot restrict the tools or change the agent's instructions per question; every question sees all tools
- answering only from tools — the agent may answer from the language model's own knowledge
- remembering past questions, several cooperating agents, answering from documents — excluded for the whole system

## Decisions
- record: steps are written to the log as they happen and the developer gets back only the answer _(rejected: steps returned with the answer; both log and answer; looking steps up later)_
- record: the agent stops after a fixed maximum of 10 steps with a plain statement that no answer was reached _(rejected: no limit; a maximum of 5; a maximum of 3)_
- record: a tool's rejection is a step outcome the agent learns from, and the agent carries on _(rejected: the question fails with the rejection)_
- record: a step shows the tool, the inputs given and the outcome _(rejected: tool and outcome without inputs)_
- record: a question no tool helps with is answered directly from the language model _(rejected: a statement that the tools on offer cannot answer it)_
- record: the answer is plain text only _(rejected: text plus the number of steps taken)_
- record: any non-blank text is a valid question _(rejected: a length limit)_
- record: when the language model is unavailable the developer gets a plain report without steps _(rejected: a report that includes the steps taken so far)_

## Open issues
- does the log also show why the agent chose a tool, or only what it chose and what came back?
- when the language model is unavailable, does the system try again by itself before reporting, or does it report at once?
