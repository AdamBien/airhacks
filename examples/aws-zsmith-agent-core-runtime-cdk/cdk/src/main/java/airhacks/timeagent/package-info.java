/// # Time Agent Infrastructure
/// > Deploy the time agent's container to AWS Bedrock AgentCore Runtime.
///
/// ## Ubiquitous language
/// - Agent image — the container holding the zb-built agent, targeting ARM64. Owned by `agentcore`.
/// - Execution role — the identity the hosted runtime assumes to pull the image and write logs. Owned by `agentcore`.
///
/// ## Decisions
/// - D1 — `agentcore` uses the AgentCore L2 constructs, which own the execution role; there is no separate `iam` BC. _(why: highest-level construct available, auto-synthesized least-privilege role; rejected: L1 `Cfn*` constructs with a hand-built role in an `iam` BC)_
///
/// ## Stack
/// - aws-cdk · base package `airhacks.timeagent`
package airhacks.timeagent;
