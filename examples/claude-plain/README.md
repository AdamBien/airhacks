# claude-plain

## About

A zero-dependency Java 25 CLI application that says hello to Claude through the official [Messages API](https://platform.claude.com/docs/en/api/messages) and renders the answer in colour. Built and packaged with [zb](https://github.com/AdamBien/zb); cloned from the [bce.design](https://bce.design) / [airails.dev](https://airails.dev) `java-cli-app` template.

The project is structured after the [Boundary Control Entity](https://bce.design) (BCE/ECB) pattern.

**Why it exists:** shows that calling Claude needs nothing beyond the JDK: `java.net.http` for the request, vendored [zjson](https://github.com/AdamBien/z-JSON-java) sources for JSON, a trimmed [zcl](https://github.com/AdamBien/zcl) enum for colours.

**Capabilities:**
- `greetings` — send a greeting to Claude and show the answer · [`spec`](src/main/java/airhacks/claudeplain/greetings/package-info.java)

## Conventions

- the greeting is taken from the arguments and defaults to `Hello, Claude!`
- prompt (cyan), answer (green) and model / stop reason / token usage (violet) go to stdout
- failures go to stderr in red with exit code 1; a declined request (refusal) is a failure
- model: `claude-opus-5-5`, with server-side refusal fallbacks enabled (`fallbacks: "default"`, beta `server-side-fallback-2026-07-01`)

## Prerequisites

Java 25+, [zb](https://github.com/AdamBien/zb), [zunit](https://github.com/AdamBien/zunit), an Anthropic API key

## Build, test & run

```
zb
export ANTHROPIC_API_KEY=...
java -jar zbo/claude-plain.jar
java -jar zbo/claude-plain.jar "Hello Claude, greetings from Java 25"
```

| Variable | Purpose |
|---|---|
| `ANTHROPIC_API_KEY` | required, sent as `x-api-key` |
| `ANTHROPIC_BASE_URL` | optional, replaces `https://api.anthropic.com` |

`zb` compiles, packages `zbo/claude-plain.jar`, and then runs [zunit](https://github.com/AdamBien/zunit) via the `post.build.hook` in `.zb`. zunit discovers `*Test.java` scripts in `test/` and runs each with `java --source 25 -ea` against the JAR; the tests talk to a local stub server, never to the real API.

## [/sbce](https://sbce.space) Quickstart

Spec-driven BCE 👉 [sbce.space](https://sbce.space): one capability spec ≡ one business component. The spec lives in the BC's `package-info.java` and is the boundary contract; a green test run is the only definition of done. The `/sbce` skill and its companions are installed from 👉 [airails.dev](https://airails.dev).

Example — a "time in business hubs" TZ utility:

```
/sbce new "show the current time in business hubs"  # intent-level (PM/BA or dev): proposes the BC carving, confirm first
/sbce new hubtime                                   # structure-level (dev): the BC is already decided — authors the spec, scaffolds boundary/control/entity
/sbce apply hubtime                                 # converge: close the spec-vs-code gap until the test loop is green
```

Bare `/sbce new` (no argument) bootstraps from the `## About` prose above — it is the inception seed a PM/BA can fill in.
