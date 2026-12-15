/// # Secrets
/// > Provide the agent with the secrets it needs to reach the LLM, read from the deployment's secret store.
///
/// ## Boundary
/// - `provide-api-key` — make the LLM API key available to the agent before it starts
///
/// ## Requirements
/// ### R1: Provide API key
/// - R1.1 — When the agent starts in a deployment, the BC shall read the LLM API key from the secret parameter the deployment names. _(why: the key must not be part of the image or the runtime's configuration)_
/// - R1.2 — The BC shall hand the API key to the agent as configuration, never persist or log it.
/// - R1.3 — If the deployment names no secret parameter, then the BC shall leave the agent's configuration untouched. _(why: outside a deployment the key comes from the developer's own configuration)_
/// - R1.4 — The BC shall read the secret from the region the parameter lives in. _(why: the parameter's identity already carries its region; no second setting to keep in sync)_
///
/// ## Out of scope
/// - Creating, rotating, and granting access to the secret — owned by the operator and the `cdk` module.
/// - Refreshing the key while the agent runs: it is read once, at startup.
/// - How the agent uses the key — owned by zsmith.
package airhacks.agent.secrets;
