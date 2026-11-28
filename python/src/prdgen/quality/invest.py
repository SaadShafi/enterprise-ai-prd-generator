"""INVEST-style quality scoring for user stories."""

from __future__ import annotations

import re
from dataclasses import dataclass, field

STORY = re.compile(
    r"(?is)^as an? (?P<persona>.+?), i want (?P<goal>.+?)(?:,? so that (?P<benefit>.+))?$"
)
VAGUE = (
    "fast",
    "quick",
    "easy",
    "user-friendly",
    "intuitive",
    "simple",
    "robust",
    "seamless",
    "efficient",
    "flexible",
    "better",
    "etc",
)
COMPOUND = re.compile(r"\b(and also|as well as|and then)\b", re.IGNORECASE)
NUMBER = re.compile(r"\d")


@dataclass
class StoryScore:
    story: str
    score: int
    hints: list[str] = field(default_factory=list)


def score_story(story: str, acceptance_criteria: list[str] | None = None) -> StoryScore:
    text = " ".join(story.split())
    hints: list[str] = []
    points = 100
    match = STORY.match(text)
    if not match:
        return StoryScore(
            text, 10, ["Use the format: As a <persona>, I want <goal>, so that <benefit>."]
        )
    if not match.group("benefit"):
        points -= 20
        hints.append("Add a 'so that' clause explaining the value (Valuable).")
    if match.group("persona").strip().lower() in {"user", "a user"}:
        points -= 10
        hints.append("Name a specific persona instead of 'user'.")
    goal = match.group("goal").lower()
    vague = [w for w in VAGUE if re.search(rf"\b{re.escape(w)}\b", goal)]
    if vague and not NUMBER.search(goal):
        points -= 20
        hints.append(
            f"Replace vague words ({', '.join(vague)}) with measurable targets (Testable)."
        )
    if COMPOUND.search(goal):
        points -= 15
        hints.append("Split compound goals into separate stories (Independent, Small).")
    if len(text.split()) > 45:
        points -= 10
        hints.append("Story is long; consider splitting it (Small).")
    criteria = acceptance_criteria or []
    if not criteria:
        points -= 15
        hints.append("Add acceptance criteria (Given / When / Then).")
    elif not all(re.search(r"(?i)\bgiven\b.*\bwhen\b.*\bthen\b", c) for c in criteria):
        points -= 5
        hints.append("Write acceptance criteria in Given / When / Then form.")
    return StoryScore(text, max(points, 0), hints)


def score_backlog(stories: list[tuple[str, list[str]]]) -> dict[str, float]:
    if not stories:
        raise ValueError("backlog is empty")
    scores = [score_story(s, c).score for s, c in stories]
    return {
        "stories": len(scores),
        "average_score": round(sum(scores) / len(scores), 1),
        "ready_ratio": round(sum(s >= 80 for s in scores) / len(scores), 3),
    }
