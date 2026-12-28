#!/usr/bin/env python3
"""Guard the artwork-tinted Material app bar and Home scroll wiring."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"


def check_home_header_blur():
    source = SOURCE.read_text()
    screen, header = source.split("fun HomeTopAppBar(", 1)
    header = header.split("fun QuickPicks(", 1)[0]
    assert "haze" not in source.lower() and ".blur(" not in source, "Keep Home free of backdrop blur"
    assert "70.dp.roundToPx()" in screen and "firstVisibleItemScrollOffset >= collapseThreshold" in screen
    assert "scrollState.firstVisibleItemIndex > 0" in screen
    assert screen.index("PullToRefreshBox(") < screen.index("HomeTopAppBar(navController, collapsed, animatedColor)")
    assert "contentPadding = PaddingValues(top = headerSpace)" in screen
    assert "tween(durationMillis = 250)" in header
    assert "dominantColorState.color" in screen and "primaryContainer" in screen
    assert "color = panelColor" in header and "Brush.horizontalGradient" in header
    assert "panelColor.luminance()" in header and "color = titleColor" in header
    assert "RoundedCornerShape(bottomStart = corner, bottomEnd = corner)" in header
    assert "(32f - 10f * progress).dp" in header
    assert "(44f - 20f * progress).sp" in header
    assert header.count("text = stringResource(Res.string.home)") == 1
    assert all(effect not in header for effect in ("Crossfade", ".alpha(", ".scale(", "graphicsLayer"))


if __name__ == "__main__":
    check_home_header_blur()
    print("PASS: artwork-tinted Material Home app bar")
