/// # Memory
/// > Keep the facts the agent is asked to remember in the deployment's AgentCore Memory and offer them to the agent as the `remember` and `recall` tools.
///
/// ## Decisions
/// - D1 — A fact is one short-term event; recall lists the events and leaves the selection to the model. _(why: an event is readable right after it is written and needs no memory strategy; rejected: long-term records, which are extracted asynchronously)_
/// - D2 — All facts share one actor and one memory session. _(why: a tool cannot see the runtime session it is called in, and a fact has to outlive that session; rejected: one memory session per runtime session)_
package airhacks.agent.memory;
