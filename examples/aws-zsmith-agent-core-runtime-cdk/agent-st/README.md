# Agent System Tests

Black-box tests invoking the deployed [agent](../agent) through the AgentCore Runtime data plane (`InvokeAgentRuntime`). No code dependency on the agent — expectations trace the `runtime` capability spec's requirement ids as literal `R1.x` labels.

## Configuration

The deployed runtime's ARN comes straight from `../cdk/target/cdk-outputs.json` — written by every `cdk deploy --outputs-file` (both `buildAndDeploy.sh` variants do this). No manual step, no intermediate file.

[zcfg](https://github.com/AdamBien/zcfg) overrides the outputs file when a `agent.arn` key is present: `~/.agent-st/app.properties`, `./app.properties`, or ad hoc via `mvn verify -Dagent.arn=…`.

The client's region derives from the ARN; AWS credentials come from the default provider chain. Without a deployment or override the tests report as skipped.

## Run

```bash
mvn verify
```
