# Features and API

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
