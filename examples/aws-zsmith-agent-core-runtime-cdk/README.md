# aws-zsmith-agent-core-runtime-cdk

A minimalistic [AWS Bedrock AgentCore Runtime](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/agents-tools-runtime.html) agent implemented with [zsmith](https://github.com/AdamBien/zsmith), a zero-dependency Java 25 AI agent harness, and deployed as an ARM64 container image via AWS CDK.

The sample agent answers every invocation with the current UTC time, read from a `utc_time` tool and returned in zsmith's result envelope: `{"response":"…","status":"success"}`. On request it also remembers facts and recalls them in later sessions, with `remember` and `recall` tools backed by [AgentCore Memory](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/memory.html).

## Modules

- [agent](agent/) — a zsmith agent serving the runtime contract: `POST /invocations` and `GET /ping` on port 8080, packaged with zsmith (`com.airhacks:zsmith` from Maven Central) as a single `agent.jar` into an [Amazon Corretto 25](https://aws.amazon.com/corretto/) container image.
- [cdk](cdk/) — Java CDK app provisioning a `bedrockagentcore.Runtime` from the agent's Dockerfile as a [container image asset](https://docs.aws.amazon.com/cdk/v2/guide/build-containers.html). Also provisions the `bedrockagentcore.Memory` the agent keeps its facts in. Outputs the runtime ARN and the SigV4-signed invocation URI.
- [agent-st](agent-st/) — system tests invoking the deployed runtime with the AWS SDK (`BedrockAgentCoreClient`).

## Prerequisites

Java 25, Maven, Docker, AWS CDK CLI, AWS credentials with a [bootstrapped](https://docs.aws.amazon.com/cdk/v2/guide/bootstrapping.html) account.

## Build and Deploy

```
./buildAndDeployDontAsk.sh
```

Builds `agent.jar`, then deploys the CDK stack without approval prompts — the container image is built and pushed during `cdk deploy`. Use `cdk/destroy.sh` to tear down.

## System Tests

```
cd agent-st && mvn verify
```

The tests read the runtime ARN from `cdk/target/cdk-outputs.json` (written on deploy); override with `-Dagent.arn=<runtime-arn>`. They are skipped when no deployment is configured.

## Configuration

The target region is set in [cdk/app.properties](cdk/app.properties) (`stack.props.region`).

### LLM

zsmith's LLM settings live in [agent/app.properties](agent/app.properties), which is copied into the container image:

```
llm.provider=bedrock
bedrock.region=us-east-1
claude.model=global.amazon.ergo-1.0
```

- `llm.provider` — selects zsmith's [Amazon Bedrock Mantle](https://github.com/AdamBien/zsmith#amazon-bedrock-mantle) client.
- `bedrock.region` — a region where Bedrock Mantle offers the model; independent of the stack's region.
- `claude.model` — a model the account has access to in that region.

The secret `bedrock.api.key` is not part of that file. The agent calls its model with a [Bedrock API key](https://docs.aws.amazon.com/bedrock/latest/userguide/api-keys.html), read at startup from a Parameter Store SecureString in the stack's region. Create it once, before the first invocation:

```
aws ssm put-parameter --region eu-central-1 --name /timeagent/bedrock.api.key --type SecureString --value bedrock-api-...
```

The stack grants the runtime's execution role read access to that parameter and passes its ARN as `BEDROCK_API_KEY_PARAMETER`. The agent reads the key once, when the runtime starts: after changing the value, redeploy or wait for a new runtime session.

### Memory

The stack provisions an AgentCore Memory without strategies, grants the runtime's execution role write and read access to its events, and passes its ARN as `AGENTCORE_MEMORY_ARN`. Each remembered fact is one short-term event, kept for 30 days; `recall` lists all of them and the model picks the relevant ones. The facts are shared by all sessions and callers.

Without `AGENTCORE_MEMORY_ARN`, for example in a local run, the agent has no `remember` and `recall` tools and only tells the time.

For a local run, `BEDROCK_API_KEY_PARAMETER` is unset and the key comes from your own configuration: `bedrock.api.key` in `~/.zsmith/app.properties` or as a `-D` system property.
