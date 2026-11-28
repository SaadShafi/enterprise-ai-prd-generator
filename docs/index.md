# AI Product Spec / PRD Generator

**Project 11 of 16 in [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab)** - LLM - lead language: **Java**

Turns meeting notes into PRDs, user stories, acceptance criteria and estimates, then pushes to JIRA after human approval.

## What you will build

**Java**

- Spring AI app with structured output
- JIRA / Confluence integration with approval workflow

**Python**

- Prompt evaluation scripts
- Quality scoring of generated stories

## Architecture at a glance

```mermaid
flowchart LR
    client["Client / upstream system"] -->|HTTPS + OAuth2 JWT| api
    subgraph java["Java 21 - Spring Boot (hexagonal)"]
        api["REST adapter<br/>/api/v1/specs"] --> uc["Use case<br/>SpecService"]
        uc --> policy["RiskPolicy<br/>(domain)"]
        uc --> audit["Audit adapter<br/>(masked)"]
        uc --> mlc["ML client adapter<br/>circuit breaker"]
    end
    subgraph py["Python 3.12 - FastAPI (clean architecture)"]
        ep["/v1/predict<br/>service token"] --> svc["PredictionService"] --> strat["ModelStrategy<br/>baseline, then trained model"]
    end
    mlc -->|REST, X-Service-Token| ep
```

Start with the [tutorial](tutorial/01-setup.md).
