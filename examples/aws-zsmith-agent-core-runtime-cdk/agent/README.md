# agent

## About

A [zsmith](https://github.com/AdamBien/zsmith) agent serving the [AWS Bedrock AgentCore Runtime](https://docs.aws.amazon.com/bedrock-agentcore/latest/devguide/agents-tools-runtime.html) contract: `POST /invocations` and `GET /ping` on port 8080. It answers every invocation with the current UTC time, read from the `utc_time` tool. In a deployment it also remembers facts and recalls them in later sessions: the `remember` and `recall` tools store and list events of the AgentCore Memory named by `AGENTCORE_MEMORY_ARN`. Without that variable both tools are absent.

zsmith (`com.airhacks:zsmith`) is resolved from Maven Central and packaged with the agent into a single executable `target/agent.jar`.

## Prerequisites

Java 25+, Maven

## Build & run

```
mvn clean package
java -jar target/agent.jar
```

```
curl localhost:8080/ping
curl -X POST -d '{"prompt":"what time is it?"}' localhost:8080/invocations
```

An invocation is answered with zsmith's result envelope: `{"response":"…","status":"success"}`.

## Configuration

zsmith loads `app.properties` from the working directory, then `~/.zsmith/app.properties`, `~/.zsmith/timeagent/app.properties` and `./timeagent/app.properties`; `-D` system properties override all of them.

- [app.properties](app.properties) holds the non-secret configuration and is copied into the container image. It allows the `utc_time`, `remember` and `recall` tools, because a server cannot confirm a tool call on stdin.
- An LLM is required. `app.properties` selects Amazon Bedrock (`llm.provider=bedrock`, `bedrock.region`, `claude.model`); for a local run pass the key with `-Dbedrock.api.key=...` or put it into `~/.zsmith/app.properties`. In a deployment the key is read from the Parameter Store. Keep keys out of the committed `app.properties`.

## Specification

The capability specs live in the package docs of [runtime](src/main/java/airhacks/agent/runtime/package-info.java) and [secrets](src/main/java/airhacks/agent/secrets/package-info.java) ([sbce.space](https://sbce.space)). [memory](src/main/java/airhacks/agent/memory/package-info.java) is a realization package without a spec.
