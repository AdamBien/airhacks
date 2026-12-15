/// # Agentcore
/// > Provision the hosted runtime that serves the agent's container image.
///
/// ## Boundary
/// - `provision-runtime` — declare the hosted agent runtime and everything it needs to run
///
/// ## Requirements
/// ### R1: Provision runtime
/// - R1.1 — When the infrastructure is synthesized, the BC shall declare an agent runtime hosting the agent's container image.
/// - R1.2 — The BC shall target ARM64 for the agent's container image. _(why: AgentCore Runtime schedules only ARM64 images)_
/// - R1.3 — The BC shall run the runtime under a least-privilege execution role.
/// - R1.4 — The BC shall expose the provisioned runtime's identity as a deployment output. _(why: the identity is needed to invoke the deployed agent)_
/// - R1.5 — The BC shall grant the runtime read access to the LLM API key held in the secret parameter store and tell the runtime where to find it. _(why: the key must never be part of the image, the template, or the runtime's configuration)_
/// - R1.6 — The BC shall deliver the traces of the runtime's invocations to the tracing service. _(why: a slow or failed invocation must be explainable without access to the running container)_
/// - R1.7 — The BC shall deliver the runtime's application logs and usage logs to a log group that the BC owns. _(why: the log group is removed with the runtime and its retention is under the BC's control)_
/// - R1.8 — The BC shall provision a memory that keeps the agent's events for 30 days.
/// - R1.9 — The BC shall grant the runtime write and read access to the events of the memory and tell the runtime where to find it. _(why: the agent keeps the facts it is asked to remember outside of its sessions)_
///
/// ## Out of scope
/// - Building the agent jar — owned by the `agent` module's build.
/// - Invoking the deployed agent.
/// - Enabling the account-wide trace search — an operator switches it on once per account, outside of the infrastructure code.
/// - Traces and events from inside the agent process.
/// - Memory strategies and long-term records: the agent uses events only.
/// - Creating the API key parameter — a SecureString is created by an operator, outside of the infrastructure code.
package airhacks.timeagent.agentcore;
