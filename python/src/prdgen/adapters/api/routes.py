"""Story-quality endpoints."""

from __future__ import annotations

from fastapi import APIRouter
from pydantic import BaseModel, ConfigDict, Field

from prdgen.quality.invest import score_backlog, score_story


class StoryIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    story: str = Field(min_length=3, max_length=2_000)
    acceptance_criteria: list[str] = Field(default_factory=list, max_length=30)


class BacklogIn(BaseModel):
    model_config = ConfigDict(extra="forbid")

    stories: list[StoryIn] = Field(min_length=1, max_length=500)


class ScoreOut(BaseModel):
    story: str
    score: int
    hints: list[str]


def build_router() -> APIRouter:
    router = APIRouter(prefix="/v1/stories")

    @router.post("/score", response_model=list[ScoreOut])
    def score(body: BacklogIn) -> list[ScoreOut]:
        return [
            ScoreOut(**score_story(s.story, s.acceptance_criteria).__dict__) for s in body.stories
        ]

    @router.post("/backlog-summary")
    def summary(body: BacklogIn) -> dict[str, float]:
        return score_backlog([(s.story, s.acceptance_criteria) for s in body.stories])

    return router
