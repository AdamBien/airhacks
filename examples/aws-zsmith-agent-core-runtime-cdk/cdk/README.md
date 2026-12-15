# Time Agent Infrastructure

Maven-based AWS CDK app deploying the [agent](../agent) module's container to [AWS Bedrock AgentCore Runtime](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/agents-tools-runtime.html). The `Runtime` L2 construct hosts the image — built from the agent's Dockerfile as an ARM64 [container image asset](https://docs.aws.amazon.com/cdk/v2/guide/build-containers.html) — and synthesizes its least-privilege execution role.

The capability spec lives in the `agentcore` business component's `package-info.java` ([SBCE](https://sbce.space)); synthesis tests trace each requirement id.

## Prerequisites

Java 25+, Maven, [AWS CDK CLI](https://docs.aws.amazon.com/cdk/latest/guide/getting_started.html), Docker (builds the ARM64 image at deploy time), [zb](https://github.com/AdamBien/zb)

## Setup

```
cdk bootstrap aws://[ACCOUNT_ID]/eu-central-1
```

## Build and Deploy

```
./buildAndDeploy.sh   # zb-builds the agent jar, mvn package, cdk deploy
./destroy.sh
mvn test              # synthesis tests, no AWS account or Docker needed
```

The stack also provisions an AgentCore `Memory` (events only, 30 days retention), grants the runtime write and read access to its events, and passes its ARN to the container as `AGENTCORE_MEMORY_ARN`.

Stack outputs: `AgentRuntimeArn` (the runtime's identity) and `AgentInvocationUri` (the SigV4-authenticated HTTP endpoint for invoking the deployed agent).

## Observability

- Traces of every invocation are delivered to X-Ray. Enable [CloudWatch Transaction Search](https://docs.aws.amazon.com/AmazonCloudWatch/latest/monitoring/Enable-TransactionSearch.html) once per account to see them.
- Application logs and usage logs are delivered to the log group `/aws/vendedlogs/bedrock-agentcore/timeagent` (one week retention, removed with the stack).
- The container's stdout and stderr land in `/aws/bedrock-agentcore/runtimes/<runtime-id>-DEFAULT`.

## Configuration

`app.properties` — `stack.props.region` pins the deployment region.

## References

- [BCE Architecture Design Pattern](https://bce.design/) - This project organizes code using the Boundary-Control-Entity pattern
- This project is a member of [Constructions Cloud](https://constructions.cloud/)

See you at: [airhacks.live](https://airhacks.live)
