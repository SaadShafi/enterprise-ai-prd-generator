# Next steps: AI Product Spec / PRD Generator

The core of this project is implemented and tested (see [Features and API](features.md)).
These are the production upgrades planned next:

- [ ] Train on the full public dataset (Synthetic meeting notes) and publish metrics in the model card
- [ ] Target architecture at scale: Draft -> review -> approve -> publish; nothing reaches JIRA without human approval.
- [ ] Observability: OpenTelemetry traces, Grafana dashboards, load-test results
- [ ] Hardening: rate limiting, signed model artifacts, SBOM and signed releases
- [ ] Demo video and a hosted live demo

## Target stack

- Spring Boot
- Spring AI
- Atlassian REST APIs
- PostgreSQL
- React / Thymeleaf
