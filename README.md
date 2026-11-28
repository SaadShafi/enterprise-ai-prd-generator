# AI Product Spec / PRD Generator

[![Java CI](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/java-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/java-ci.yml) [![Python CI](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/python-ci.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/python-ci.yml) [![CodeQL](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/codeql.yml/badge.svg)](https://github.com/SaadShafi/enterprise-ai-prd-generator/actions/workflows/codeql.yml) ![License](https://img.shields.io/badge/license-Apache--2.0-blue) ![Java](https://img.shields.io/badge/Java-21-orange) ![Python](https://img.shields.io/badge/Python-3.12-blue)

> **Project 11 of 16** in [**Enterprise AI Lab**](https://github.com/SaadShafi/enterprise-ai-lab): open-source, production-grade AI in Java + Python.
> Category: **LLM** - Lead language: **Java**

Turns meeting notes into PRDs, user stories, acceptance criteria and estimates, then pushes to JIRA after human approval.

## What's implemented

### Java spec engine (`domain/spec`)
- **Meeting-notes parser**: classifies each line as a requirement, decision, action item (with owner), risk or open question, using cue phrases
- **User-story generator**: turns requirements into "As a <persona>, I want <goal>, so that <benefit>". The persona is inferred from the text
- **Acceptance criteria** in Given / When / Then form for every story
- **INVEST checks**: flags vague, untestable wording ("fast", "user-friendly" without a number), compound stories ("and also") and oversized stories
- **Story-point estimation** (Fibonacci) from complexity signals: integrations, security, data migration, UI and reporting
- **PRD renderer**: Markdown PRD with overview, decisions, user stories, acceptance criteria, risks, open questions and action items
- **Approval workflow**: DRAFT, IN_REVIEW, APPROVED, PUBLISHED. Nothing reaches the tracker without approval, and the author cannot approve their own spec
- **Tracker adapter port**: a JIRA Cloud REST v3 adapter builds the issue payloads. Credentials come from configuration only

### Python story-quality scorer (`quality/`)
- Scores any user story 0-100 against INVEST-style rules, returns concrete improvement hints, and evaluates whole backlogs

## API

| Method | Path | Service | Purpose |
| --- | --- | --- | --- |
| POST | `/api/v1/specs` | Java | Meeting notes in, draft PRD and stories out |
| POST | `/api/v1/specs/{id}/submit` | Java | Send for review |
| POST | `/api/v1/specs/{id}/approve` | Java | Approve (reviewer must differ from author) |
| POST | `/api/v1/specs/{id}/publish` | Java | Publish approved stories to the tracker |
| GET | `/api/v1/specs/{id}` | Java | Spec status, PRD Markdown and stories |
| POST | `/v1/stories/score` | Python | Quality score and hints for user stories |


## Architecture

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

| | Java (enterprise) | Python (AI) |
| --- | --- | --- |
| Role | Spring AI app with structured output<br/>JIRA / Confluence integration with approval workflow | Prompt evaluation scripts<br/>Quality scoring of generated stories |
| Framework | Spring Boot 3, Java 21 | FastAPI, Python 3.12 |
| Architecture | Hexagonal (ports and adapters), enforced by ArchUnit | Clean architecture |

**Target stack:** Spring Boot, Spring AI, Atlassian REST APIs, PostgreSQL, React / Thymeleaf

**Design patterns:** Builder (prompt templates), Template Method (document generation), Adapter (JIRA / Linear / Azure DevOps), Command, Human-in-the-Loop

**System design:** Draft -> review -> approve -> publish; nothing reaches JIRA without human approval.

**Big data:** Not needed.

## Quick start

```bash
git clone https://github.com/SaadShafi/enterprise-ai-prd-generator.git && cd enterprise-ai-prd-generator

# Python model service
cd python && uv sync && uv run pytest
ML_ENVIRONMENT=dev uv run uvicorn prdgen.main:app --reload   # http://localhost:8000/docs

# Java enterprise service (new terminal)
cd java && ./gradlew test bootRun                                  # http://localhost:8080

# Or the whole stack
cp .env.example .env && docker compose up --build
```

## Security

Security is a prerequisite here, not an afterthought:

- OAuth2/OIDC JWT with the `ai.analyze` scope, deny-by-default authorisation
- Validation at every boundary, request size limits, no internal errors leaked
- Service-to-service token (constant-time check); the service refuses to start without secrets outside dev
- Fail-safe circuit breaker: a model outage routes cases to manual review, never auto-approves
- Masked identifiers in the audit trail; non-root, minimal container images
- CodeQL, Dependabot, dependency review and pip-audit on every change

Project focus: Least-privilege OAuth scopes for Atlassian; No client data in logs; Tenant isolation.
See the [threat model](docs/security/threat-model.md) and [SECURITY.md](SECURITY.md).

## Tutorial

A step-by-step tutorial lives in [`docs/`](docs/index.md) (MkDocs Material):
[setup](docs/tutorial/01-setup.md) - [architecture](docs/tutorial/02-architecture.md) -
[Python service](docs/tutorial/03-python-model-service.md) - [Java service](docs/tutorial/04-java-service.md) -
[security](docs/tutorial/05-security.md) - [deploy and extend](docs/tutorial/06-deploy-and-extend.md)

```bash
pip install mkdocs-material && mkdocs serve   # http://localhost:8000
```

## Repository layout

```text
java/      Spring Boot service (domain, application, adapter, config)
python/    FastAPI model service (domain, application, adapters)
docs/      Tutorial, system design, ADRs, threat model, model card, roadmap
.github/   CI (Java, Python, CodeQL, docs, dependency review), Dependabot, templates
```

## Contributing

Contributions are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md).

## License

[Apache License 2.0](LICENSE). Built by [Muhammad Saad Shafi](https://saadshafi.com) as part of [Enterprise AI Lab](https://github.com/SaadShafi/enterprise-ai-lab).
