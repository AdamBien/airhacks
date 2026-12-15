# input-output-claude-agent

A Claude agent in Java, running on GitHub Copilot, that reads a text file, rewrites its content in the voice of Yoda, and writes the result to another file. Reading and writing are tools implemented as Java methods and executed in the local JVM.

## How it works

The agent loop is hosted by the native Copilot runtime. The [Copilot SDK for Java](https://github.com/microsoft/copilot-sdk/tree/main/java) loads it into the JVM and talks to it over JSON-RPC. The session declares two custom tools, `read_text_file` and `write_text_file`. Each tool call is dispatched by the SDK to the handler of the tool, which delegates to the corresponding method in `FileTools`.

```mermaid
sequenceDiagram
    participant App as App (local JVM)
    participant CLI as Copilot runtime (in-process)
    App->>CLI: user message: transform input.txt to yoda.txt
    CLI->>App: read_text_file(path)
    App->>CLI: file content
    CLI->>App: write_text_file(path, content)
    App->>CLI: confirmation
    CLI->>App: final message, session idle
```

Components:

- [transformation](src/main/java/airhacks/yoda/transformation): command line arguments, agent definition, session handling
- [files](src/main/java/airhacks/yoda/files): the file tools, confined to the working directory

## Prerequisites

- Java 25
- Maven
- A Copilot subscription and a login: the one of the Copilot CLI (`copilot`, then `/login`), or a token in `COPILOT_GITHUB_TOKEN`, `GH_TOKEN` or `GITHUB_TOKEN`

The Copilot CLI itself is not required: the runtime is a Maven dependency.

## Build and Run

```
mvn package
java -jar target/input-output-claude-agent.jar [input] [output]
```

`input` defaults to `input.txt`, `output` to `yoda.txt`. Both are relative to the current directory.

The runtime is a native library, shipped in one jar per platform. The build picks the one matching the build machine (macOS, Linux and Windows on x64, macOS and Linux on arm64), so the resulting jar runs on that platform only. Another one is selected with `-Dcopilot.runtime=`, for example `linuxmusl-x64`.

## Configuration

Model, system prompt, and tool declarations are defined in `AgentDefinition` and passed with every new session. Nothing is stored on a server: the session is closed after the transformation.

The model id has to be one offered by your Copilot plan. `/model` in the Copilot CLI lists them.

## Constraints

- Tool paths are chosen by the model. Paths resolving outside of the working directory are rejected.
- The system prompt replaces the one of the coding agent, and the session is restricted to the two file tools. No permission handler is registered, so the runtime denies everything asking for a permission: the shell, file and web tools built into the runtime are not usable.
- The runtime runs inside of the JVM without isolation: a crash of the native library ends the JVM.
