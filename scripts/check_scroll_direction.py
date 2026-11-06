#!/usr/bin/env python3
"""Protect snapshot-safe scroll tracking; this is not a runtime/compile test."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/extension/UIExt.kt"


def function_body(source, receiver):
    start = source.index(f"fun {receiver}.isScrollingUp(): State<Boolean> {{")
    opening = source.index("{", start)
    depth = 1
    end = opening + 1
    while depth:
        depth += (source[end] == "{") - (source[end] == "}")
        end += 1
    return source[opening + 1:end - 1]


def check_scroll_direction():
    source = SOURCE.read_text()
    bodies = []
    for receiver in ("LazyListState", "LazyGridState"):
        body = function_body(source, receiver)
        assert "derivedStateOf" not in body, f"{receiver}: direction reads must not mutate history inside derivedStateOf"
        assert "mutableIntStateOf" not in body, f"{receiver}: keep history local to the collector, not snapshot state"
        assert "val scrollingUp = remember(this) { mutableStateOf(true) }" in body
        assert "LaunchedEffect(this)" in body, f"{receiver}: cancel tracking when the scroll state leaves composition or changes"
        assert "snapshotFlow { firstVisibleItemIndex to firstVisibleItemScrollOffset }" in body
        assert ".collect { (index, offset) ->" in body
        assert "scrollingUp.value = if (index > 0)" in body
        assert "previousIndex > index" in body and "previousScrollOffset >= offset" in body
        assert "previousIndex = index" in body and "previousScrollOffset = offset" in body
        assert "return scrollingUp" in body, f"{receiver}: preserve the State<Boolean> API"
        bodies.append(body)
        print(f"PASS: {receiver} scroll tracker uses pure observation and collector-local history")
    assert bodies[0] == bodies[1], "List and grid tracking must keep the same direction semantics"


if __name__ == "__main__":
    try:
        check_scroll_direction()
    except AssertionError as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("VERDICT: PASS")
