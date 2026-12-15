# input-output-claude-agent

A Claude agent in Java that reads a text file, rewrites its content in the voice of Yoda, and writes the result to another file. Reading and writing are tools implemented as Java methods and executed in the local JVM.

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

- [transformation](src/main/java/airhacks/yoda/transformation): command line arguments, agent definition, session and event handling
- [files](src/main/java/airhacks/yoda/files): the file tools, confined to the working directory

## Prerequisites

- Java 25
- Maven
- Anthropic credentials: `ant auth login`, or an API key in `ANTHROPIC_API_KEY`

## Build and Run

```
mvn package
java -jar target/input-output-claude-agent.jar [input] [output]
```

`input` defaults to `input.txt`, `output` to `yoda.txt`. Both are relative to the current directory.

## Configuration

Agent and environment are persistent on the server. The first run creates them and stores their ids in `.yoda-agent.properties` in the current directory. Subsequent runs reuse them.

Model, system prompt, and tool declarations are defined in `AgentDefinition`. A change takes effect only for a newly created agent: delete `.yoda-agent.properties` and run again. The previous agent remains on the server.

## Constraints

- Tool paths are chosen by the model. Paths resolving outside of the working directory are rejected.
- Managed Agents bills session runtime in addition to tokens and retains the session history until the session is deleted.
