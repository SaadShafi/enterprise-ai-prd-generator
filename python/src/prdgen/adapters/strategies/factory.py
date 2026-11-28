"""Chooses the model strategy served by /v1/predict."""

from prdgen.adapters.strategies.baseline import BaselineStrategy
from prdgen.domain.ports import ModelStrategy


def build_strategy() -> ModelStrategy:
    return BaselineStrategy()
