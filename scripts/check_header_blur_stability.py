#!/usr/bin/env python3
"""Source guards for capture reuse/style identity, not an Android flicker test."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UI = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen"


def check_header_blur_stability():
    versions = (ROOT / "gradle/libs.versions.toml").read_text()
    version = re.search(r'^haze = "([\d.]+)"$', versions, re.MULTILINE)
    assert version and tuple(map(int, version.group(1).split("."))) >= (2, 1, 0), "Use Haze's capture-reuse and observed-style fixes"
    for path, color in ((UI / "home/HomeScreen.kt", "pageBackground"),
                        (UI / "library/LibraryDynamicPlaylistScreen.kt", "containerColor")):
        source = path.read_text()
        keys, style = source.split("val headerBlurStyle = remember(", 1)[1].split(") {", 1)
        assert keys == f"{color}, headerBlurMask", "Theme/density changes must refresh the style, not every opacity frame"
        style = style.split("\n    }", 1)[0]
        assert "HazeBlurStyle {" in style and "alpha(headerBlurAlpha.value)" in style
        assert "val headerBlurAlpha = animateFloatAsState(" in source
        assert "performanceMode = HazePerformanceMode.Quality" in source, "Do not introduce temporal sampling changes without device evidence"


if __name__ == "__main__":
    try:
        check_header_blur_stability()
    except (AssertionError, ValueError) as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("PASS: capture-reuse fixes, remembered header styles and deferred opacity reads")
    print("VERDICT: PASS")
