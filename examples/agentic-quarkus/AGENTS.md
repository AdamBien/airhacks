# AGENTS.md

## Project Overview

Quarkus MicroProfile template using Boundary-Control-Entity (BCE) architectural pattern. The project demonstrates clean separation of concerns with JAX-RS resources, MicroProfile Config, CDI, and Health checks.

## Architecture

Follows the [BCE pattern](https://bce.design).

### Modules

- `service/` - Main Quarkus application with BCE structure
- `service-st/` - System tests using MicroProfile REST Client

## Build & Test

### Development Mode

The agent calls an Anthropic model; the service does not start without `ANTHROPIC_API_KEY` in the environment.

```bash
cd service
export ANTHROPIC_API_KEY=...
mvn quarkus:dev
```

Ask the agent a question; each tool it uses is written to the log:

```bash
curl -X POST -H "Content-Type: text/plain" -d "What is 2 divided by 3?" localhost:8080/agent
```

### Build

```bash
mvn clean package
```

### Run System Tests

System tests require the service to be running:

```bash
# Terminal 1: Start service
cd service
mvn quarkus:dev

# Terminal 2: Run system tests
cd service-st
mvn verify
```

### Package

```bash
mvn package
```

## Dependencies

**IMPORTANT**: Always ask before adding new dependencies to `pom.xml`. This project minimizes external dependencies and relies on Java SE APIs and MicroProfile standards.