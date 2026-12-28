#!/usr/bin/env python3
"""Guard the solid Material app bar and Home scroll wiring."""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"


def check_home_header_blur():
    source = SOURCE.read_text()
    screen, header = source.split("fun HomeTopAppBar(", 1)
    header = header.split("fun QuickPicks(", 1)[0]
    assert "haze" not in source.lower() and ".blur(" not in source, "Keep Home free of backdrop blur"
    assert "TopAppBarDefaults.exitUntilCollapsedScrollBehavior()" in screen
    assert ".nestedScroll(appBarScroll.nestedScrollConnection)" in screen
    assert screen.index("HomeTopAppBar(navController, appBarScroll)") < screen.index("PullToRefreshBox(")
    assert "topAppBarHeightPx" not in screen, "The app bar already occupies layout space"
    assert "appBarScroll.state.heightOffset = 0f" in screen, "Expand the bar on Home reselection"
    assert "MediumFlexibleTopAppBar(" in header and "scrollBehavior = scrollBehavior" in header
    assert "containerColor = MaterialTheme.colorScheme.surface," in header
    assert "scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer," in header


if __name__ == "__main__":
    check_home_header_blur()
    print("PASS: solid Material Home app bar")
