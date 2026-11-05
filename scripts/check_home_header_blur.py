#!/usr/bin/env python3
"""Check Home's backdrop wiring and style, not compiler or rendered output."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"


def check_home_header_blur():
    source = SOURCE.read_text()
    screen = source.split("fun HomeScreen(", 1)[1].split("fun HomeTopAppBar(", 1)[0]
    content, header = screen.split("        AnimatedContent(", 1)

    assert "val headerHazeState = rememberHazeState()" in content, "Home needs a remembered backdrop"
    assert "Modifier.hazeSource(headerHazeState)" in content, "Capture the scrolling content"
    assert "hazeSource(" not in header, "Do not capture the header into its own backdrop"
    assert "Modifier.background(pageBackground)" not in header, "Scrolled header must not paint an opaque background"
    assert re.search(r"if \(target\)\s*\{\s*Modifier.background\(Color.Transparent\)", header), "Keep the header clear at the top"
    assert re.search(r"else\s*\{\s*Modifier.hazeBlur\(", header), "Blur only the scrolled header"
    assert "input = HazeInput.Sources(headerHazeState)" in header
    assert "style = headerBlurStyle" in header

    style = content.split("val headerBlurStyle = HazeBlurStyle {", 1)[1].split("\n    }", 1)[0]
    assert "blurEnabled(true)" in style, "Enable real blur, including supported older Android paths"
    radius = re.search(r"blurRadius\(([\d.]+)\.dp\)", style)
    assert radius and float(radius.group(1)) > 0, "Backdrop needs a nonzero blur radius"
    tint = re.search(r"HazeColorEffect.tint\(pageBackground.copy\(alpha = ([\d.]+)f\)\)", style)
    assert tint and 0 < float(tint.group(1)) < 1, "Tint must remain translucent in light and dark themes"
    assert "colorEffects(listOf(tint))" in style
    assert "fallbackColorEffect(tint)" in style, "Fallback must also remain translucent"
    assert "mask(" in style and "smoothScrimBrush(" in style, "Blur needs a smooth bottom opacity mask"
    assert "from = Color.Black" in style, "Keep the upper blur fully visible"
    assert "to = Color.Black.copy(alpha = 0f)" in style, "The blur must disappear completely at its bottom edge"
    assert "startFraction = 0.7f" in style, "Confine the smooth fade to the bottom 30%"
    assert "mask(" not in header and "drawWithContent(" not in header, "Mask the blur, not the foreground controls"
    assert "HomeTopAppBar(navController)" in header and "ExpressiveHomeButtonGroup(" in header
    assert ".blur(" not in header, "Do not blur the foreground title or buttons"


if __name__ == "__main__":
    try:
        check_home_header_blur()
    except AssertionError as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("PASS: Home backdrop wiring and translucent blur style")
    print("VERDICT: PASS")
