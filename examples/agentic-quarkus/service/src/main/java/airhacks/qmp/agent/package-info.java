/// # Agent
/// > Answer one question by letting the agent choose among the tools until it can answer, and write each step to the log as it happens.
///
/// ## Boundary
/// - `ask-question` — ask a question in plain language and get the answer
///
/// ## Requirements
/// ### R1: Ask a question
/// - R1.1 — When a developer asks a question a tool helps with, the BC shall return the answer of the language model as plain text.
/// - R1.2 — When the agent uses a tool, the BC shall write the step to the log with the tool name, the inputs and the outcome.
/// - R1.3 — When a developer asks a question no tool helps with, the BC shall return the answer of the language model without a step.
/// - R1.4 — When the agent answers without a tool, the BC shall write to the log that the agent used no tool.
/// - R1.5 — If a tool rejects its inputs, then the BC shall write the rejection to the log as the outcome of the step.
/// - R1.6 — If a tool rejects its inputs, then the BC shall give the rejection to the agent and let the agent continue.
/// - R1.7 — If the agent needs more than 10 steps for one question, then the BC shall stop and state that no answer was reached.
/// - R1.8 — If the language model is unavailable, then the BC shall report that the question cannot be answered right now.
/// - R1.9 — If the question is missing or blank, then the BC shall reject the request and name the question.
/// - R1.10 — The BC shall answer each question independently of every earlier question.
///
/// ## Decisions
/// - D1 — The agent is a declarative AI service of the Quarkus LangChain4j extension; the extension runs the loop. _(rejected: a hand-written loop)_
/// - D2 — Steps are written to the log as they happen and the developer gets back only the answer. _(rejected: steps returned with the answer; both log and answer; looking steps up later)_
/// - D3 — The agent stops after a fixed maximum of 10 steps with a plain statement that no answer was reached. _(rejected: no limit; a maximum of 5; a maximum of 3)_
/// - D4 — A tool's rejection is a step outcome the agent learns from, and the agent carries on. _(rejected: the question fails with the rejection)_
/// - D5 — A step shows the tool, the inputs given and the outcome. _(rejected: tool and outcome without inputs)_
/// - D6 — A question no tool helps with is answered directly from the language model. _(rejected: a statement that the tools on offer cannot answer it)_
/// - D7 — The answer is plain text only. _(rejected: text plus the number of steps taken)_
/// - D8 — Any non-blank text is a valid question. _(rejected: a length limit)_
/// - D9 — When the language model is unavailable the developer gets a plain report without steps. _(rejected: a report that includes the steps taken so far)_
///
/// ## Out of scope
/// - returning the steps with the answer — steps are visible in the log only
/// - looking up the steps of a past question — nothing is kept per question
/// - developer steering — every question sees all tools and the same instructions
/// - remembering past questions, several cooperating agents, answering from documents
package airhacks.qmp.agent;
