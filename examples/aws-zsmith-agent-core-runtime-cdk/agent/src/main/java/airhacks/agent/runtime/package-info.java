/// # Runtime
/// > Serve the AgentCore Runtime service contract with a zsmith agent: answer invocations with the current time, remember and recall facts on request, and report health.
///
/// ## Boundary
/// - `invoke-agent` — answer an invocation with the current time
/// - `check-health` — report the agent's readiness
///
/// ## Requirements
/// ### R1: Invoke agent
/// - R1.1 — When an invocation is received, the BC shall answer with the current instant in UTC.
/// - R1.2 — The BC shall read the current instant from a tool, never from the model. _(why: a model has no clock; the tool keeps the answer deterministic)_
/// - R1.3 — If the invocation prompt is malformed or unrelated to time, then the BC shall still answer with the current time. _(why: every invocation is a time request by design)_
/// - R1.4 — The BC shall represent the instant in ISO-8601 format. _(why: machine-readable and timezone-unambiguous, confirmed over plain text and prose)_
///
/// ### R2: Check health
/// - R2.1 — When health is checked, the BC shall report healthy.
///
/// ### R3: Remember and recall facts
/// - R3.1 — When an invocation asks to remember a fact, the BC shall store the fact in the memory the deployment names.
/// - R3.2 — When an invocation asks for a remembered fact, the BC shall answer with the fact from the memory.
/// - R3.3 — The BC shall answer with a remembered fact in every later session. _(why: a session and its conversation end; a fact the user asked to keep must not)_
/// - R3.4 — If the deployment names no memory, then the BC shall serve invocations without remembering and recalling. _(why: outside a deployment there is no memory to reach)_
///
/// ## Out of scope
/// - Time zones other than UTC.
/// - Separating the facts of different users: every caller reads and extends the same facts.
/// - Forgetting a single fact: facts expire with the memory's retention period.
/// - Storing and listing the facts — realized by the `memory` package; provisioning the memory — owned by the `cdk` module.
/// - The AgentCore wire contract (`/invocations`, `/ping`, result envelope, session scoping) — owned by zsmith's `agentcore`.
/// - The reasoning loop and the LLM protocol — owned by zsmith.
/// - Deployment to AWS Bedrock AgentCore Runtime — owned by the `cdk` module.
package airhacks.agent.runtime;
