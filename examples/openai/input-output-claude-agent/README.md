# input-output-claude-agent

An OpenAI agent in Java that reads a text file, rewrites its content in the voice of Yoda, and writes the result to another file. Reading and writing are tools implemented as Java methods and executed in the local JVM.

The name is kept from the Claude agent this project was ported from. The model is an OpenAI model.

## How it works

The agent loop runs in the local JVM on top of the [Responses API](https://developers.openai.com/api/reference/java). The request declares two function tools, `read_text_file` and `write_text_file`. Each function call in a response is executed by the corresponding method in `FileTools`, and the results are sent with the next request, which refers to the previous response. The loop ends with the first response without a function call.

```mermaid
sequenceDiagram
    participant App as App (local JVM)
    participant API as Responses API
    App->>API: instruction: transform input.txt to yoda.txt
    API->>App: function call: read_text_file(path)
    App->>API: file content
    API->>App: function call: write_text_file(path, content)
    App->>API: confirmation
    API->>App: final message
```

Components:

- [transformation](src/main/java/airhacks/yoda/transformation): command line arguments, agent definition, agent loop
- [files](src/main/java/airhacks/yoda/files): the file tools, confined to the working directory

## Prerequisites

- Java 25
- Maven
- An OpenAI API key in `OPENAI_API_KEY`

## Build and Run

```
mvn package
java -jar target/input-output-claude-agent.jar [input] [output]
```

`input` defaults to `input.txt`, `output` to `yoda.txt`. Both are relative to the current directory.

## Configuration

Model, system prompt, and tool declarations are defined in `AgentDefinition` and sent with every request. Nothing has to be created on the server in advance.

## Constraints

- Tool paths are chosen by the model. Paths resolving outside of the working directory are rejected.
- The loop stops with an error after 10 requests without a final answer.
- Each request continues from the previous response, which requires the responses to be stored by OpenAI. Organizations with zero data retention have to send the complete conversation with every request instead.
- The project depends on `openai-java-responses`, the part of the SDK covering the Responses API only.
