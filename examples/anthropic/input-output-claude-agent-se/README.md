# input-output-claude-agent

A Claude agent in plain Java 25 that reads a text file, rewrites its content in the voice of Yoda, and writes the result to another file. Reading and writing are tools implemented as Java methods and executed in the local JVM.

The application has no binary dependencies: it talks to the REST API with `java.net.http.HttpClient` and reads the session events as a `Stream` of server-sent lines. JSON is handled by [zjson](https://github.com/AdamBien/z-JSON-java), three `org.json` source files compiled with the application.

## How it works

The agent loop is hosted by [Claude Managed Agents](https://platform.claude.com/docs/en/managed-agents/overview) (beta). The agent declares two custom tools, `read_text_file` and `write_text_file`. Each tool call arrives as an event on the session stream, is executed by the corresponding method in `FileTools`, and its result is sent back to the session.

```mermaid
sequenceDiagram
    participant App as App (local JVM)
    participant Session as Managed Agents session
    App->>Session: user message: transform input.txt to yoda.txt
    Session->>App: read_text_file(path)
    App->>Session: file content
    Session->>App: write_text_file(path, content)
    App->>Session: confirmation
    Session->>App: final message, session idle
```

Components:

- [transformation](src/main/java/airhacks/yoda/transformation): command line arguments, agent definition, session and event handling, HTTP access to Managed Agents
- [files](src/main/java/airhacks/yoda/files): the file tools, confined to the working directory

## Claude APIs

The application uses the REST API of [Claude Managed Agents](https://platform.claude.com/docs/en/managed-agents/overview) and nothing else. The Messages API is not called: the model is invoked by the hosted agent loop.

| Request | Purpose | Sent |
|---|---|---|
| `POST /v1/agents` | creates the agent: model, system prompt, the two custom tools | first run only |
| `POST /v1/environments` | creates the cloud environment without network access | first run only |
| `POST /v1/sessions` | starts a session referencing agent and environment | every run |
| `GET /v1/sessions/{id}/events/stream` | opens the server-sent event stream of the session | every run |
| `POST /v1/sessions/{id}/events` | sends the user message and the tool results | once per message and tool call |

Every request carries three headers:

| Header | Value |
|---|---|
| `x-api-key` | content of `ANTHROPIC_API_KEY` |
| `anthropic-version` | `2026-10-21` |
| `anthropic-beta` | `managed-agents-2026-04-01` |

Events sent to the session:

- `user.message`: the instruction naming the input and the output file
- `user.custom_tool_result`: the result of a tool call, referencing it by `custom_tool_use_id`, with `is_error` set for a failed call

Events read from the stream, all others are ignored:

- `agent.custom_tool_use`: a call of `read_text_file` or `write_text_file` with its `input`
- `agent.message`: text of the agent, printed to the console
- `session.status_idle`: ends the run, unless its `stop_reason` is `requires_action`, which means the session waits for a tool result
- `session.status_terminated`: ends the run
- `session.error`: aborts the run with an exception

Requests and headers are defined in [ManagedAgents](src/main/java/airhacks/yoda/transformation/control/ManagedAgents.java), the request bodies in [AgentDefinition](src/main/java/airhacks/yoda/transformation/control/AgentDefinition.java), and the event handling in [YodaAgent](src/main/java/airhacks/yoda/transformation/control/YodaAgent.java).

## Prerequisites

- Java 25
- [zb](https://github.com/AdamBien/zb) and [zunit](https://github.com/AdamBien/zunit)
- an Anthropic API key in `ANTHROPIC_API_KEY`

## Build and Run

```
zb
java -jar zbo/input-output-claude-agent.jar [input] [output]
```

`zb` compiles, packages, and runs the zunit tests in `test/` as post-build hook.

`input` defaults to `input.txt`, `output` to `yoda.txt`. Both are relative to the current directory.

## Configuration

Agent and environment are persistent on the server. The first run creates them and stores their ids in `.yoda-agent.properties` in the current directory. Subsequent runs reuse them.

Model, system prompt, and tool declarations are defined in `AgentDefinition`. A change takes effect only for a newly created agent: delete `.yoda-agent.properties` and run again. The previous agent remains on the server.

`ANTHROPIC_BASE_URL` overrides the API endpoint, `https://api.anthropic.com` by default.

## Constraints

- Only API keys are supported. The credentials of `ant auth login` are not read.
- Failed requests are not retried.
- Tool paths are chosen by the model. Paths resolving outside of the working directory are rejected.
- Managed Agents bills session runtime in addition to tokens and retains the session history until the session is deleted.
