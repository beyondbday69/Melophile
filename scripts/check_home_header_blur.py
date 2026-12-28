#!/usr/bin/env python3
"""Guard the compact app bar and Home scroll wiring."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"


def check_home_header_blur():
    source = SOURCE.read_text()
    screen, header = source.split("fun HomeTopAppBar(", 1)
    header = header.split("fun QuickPicks(", 1)[0]
    assert "haze" not in source.lower() and ".blur(" not in source, "Keep Home free of backdrop blur"
    assert "visible = !isHeaderScrolled || isScrollingUp" in screen
    assert screen.index("HomeTopAppBar(navController)") < screen.index("PullToRefreshBox(")
    assert "WindowInsets.statusBars.only(WindowInsetsSides.Top)" in screen
    assert "animatedColor.copy(alpha = 0.45f)" in screen
    assert "HomeExpandedHeight" not in source and "headerSpace" not in source
    assert "Arrangement.SpaceBetween" in header and "typo().displaySmall.copy(" in header
    assert "panelHeight" not in header and "animateFloatAsState" not in header
    assert header.count("text = stringResource(Res.string.home)") == 1
    assert all(effect not in header for effect in ("Crossfade", ".alpha(", ".scale(", "graphicsLayer"))


if __name__ == "__main__":
    check_home_header_blur()
    print("PASS: compact Home app bar")
