import pytest
from fastapi.testclient import TestClient
from pydantic import SecretStr

from prdgen.adapters.api.app import create_app
from prdgen.config import Settings
from prdgen.quality.invest import score_backlog, score_story

TOKEN = "q" * 40
GOOD = (
    "As a branch manager, I want a daily report of failed transfers, "
    "so that I can call affected customers"
)
AC = ["Given failed transfers exist When the report runs at 08:00 Then the manager receives a list"]


def test_good_story_scores_high() -> None:
    result = score_story(GOOD, AC)
    assert result.score == 100 and result.hints == []


def test_weak_story_gets_hints() -> None:
    result = score_story("As a user, I want the app to be fast and also easy")
    assert result.score < 50
    assert any("measurable" in h for h in result.hints)
    assert any("Split" in h for h in result.hints)
    assert score_story("make it better").score == 10
    assert score_story(GOOD, ["the report works"]).score == 95
    assert any("long" in h for h in score_story(GOOD + " " + "x " * 40, AC).hints)


def test_backlog() -> None:
    summary = score_backlog([(GOOD, AC), ("As a user, I want stuff", [])])
    assert summary["stories"] == 2 and summary["ready_ratio"] == 0.5
    with pytest.raises(ValueError):
        score_backlog([])


def test_api() -> None:
    client = TestClient(create_app(Settings(environment="test", service_token=SecretStr(TOKEN))))
    h = {"X-Service-Token": TOKEN}
    body = {"stories": [{"story": GOOD, "acceptance_criteria": AC}]}
    assert client.post("/v1/stories/score", json=body, headers=h).json()[0]["score"] == 100
    assert (
        client.post("/v1/stories/backlog-summary", json=body, headers=h).json()["average_score"]
        == 100
    )
