# ADR 0001: Java for the enterprise service, Python for models

**Status:** Accepted

## Context

AI Product Spec / PRD Generator needs both state-of-the-art ML tooling and enterprise-grade integration,
security and operability.

## Decision

Python owns training, evaluation and inference (Prompt evaluation scripts, Quality scoring of generated stories).
Java owns the public API, security, workflows and integration (Spring AI app with structured output, JIRA / Confluence integration with approval workflow).
They communicate over a versioned HTTP contract (`POST /v1/predict`) and, where
streaming is needed, Kafka events with a schema registry. Lead language for this project:
**Java**.

## Consequences

- Each side uses its strongest ecosystem; no logic is written twice.
- The contract must be versioned and tested on both sides.
- Two build toolchains in CI (Gradle and uv).
