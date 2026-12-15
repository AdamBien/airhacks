/// # Time Agent
/// > Answer every AgentCore Runtime invocation with the current UTC time and keep the facts a caller asks to remember.
///
/// ## Ubiquitous language
/// - Invocation — a single AgentCore Runtime request for the agent's answer. Owned by `runtime`.
/// - Current time — the present UTC instant, ISO-8601 formatted. Owned by `runtime`.
/// - API key — the credential the agent presents to the LLM. Owned by `secrets`.
/// - Fact — one sentence a caller asked the agent to remember. Owned by `runtime`, kept by `memory`.
/// - Memory — the store outside the agent that keeps the facts beyond a session, named by the deployment.
///
/// ## Interactions
/// - `secrets` and `runtime` do not call each other: the application entry point provides the API key first, then serves the runtime.
/// - `runtime` calls `memory`, a realization package without a boundary, for the tools that store and list facts.
///
/// ## Decisions
/// - D1 — `runtime` and `timeteller` are separate BCs. _(why: the AgentCore service contract and the domain answer evolve independently; rejected: single `timeagent` BC)_ — superseded by D2.
/// - D2 — `timeteller` is folded into `runtime`; the system is a single BC. _(why: one tiny domain answer does not warrant a second boundary; rejected: the two-BC split of D1)_
/// - D3 — The agent is a [zsmith](https://github.com/AdamBien/zsmith) agent resolved from Maven Central; zsmith serves the AgentCore contract and runs the reasoning loop. _(why: the contract server and the agentic loop are framework concerns; rejected: the hand-written `jdk.httpserver` endpoint without an LLM)_
/// - D4 — Reading the LLM API key from the deployment's secret store is its own BC, `secrets`. _(why: the secret store and its AWS SDK dependency are unrelated to the AgentCore contract; rejected: a control inside `runtime`, the key as a plaintext environment entry)_
/// - D5 — The LLM is reached through Amazon Bedrock with a stored Bedrock API key. _(why: the model is billed and governed in the AWS account the agent runs in; rejected: the native Anthropic API with an Anthropic key)_
/// - D6 — Remembering and recalling is behaviour of `runtime`, realized by the package `memory` on AgentCore Memory. _(why: the tools are called by the agent loop only, never from outside the system; rejected: an own `memory` BC, the tools inside `runtime`)_
///
/// ## Stack
/// - java-cli-app (Maven) · zsmith-agent · base package `airhacks.agent`
package airhacks.agent;
