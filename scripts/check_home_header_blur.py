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
    assert radius and float(radius.group(1)) == 24, "Preserve the 24dp backdrop blur"
    tint = re.search(r"HazeColorEffect.tint\(pageBackground.copy\(alpha = ([\d.]+)f\)\)", style)
    assert tint and float(tint.group(1)) == 0.2, "Preserve the 20% translucent tint in light and dark themes"
    assert "colorEffects(listOf(tint))" in style
    assert "fallbackColorEffect(tint)" in style, "Fallback must also remain translucent"
    assert "mask(" not in style, "Keep full blur behind the tabs; never fade within the measured header"
    fade_style = content.split("val headerFadeBlurStyle = headerBlurStyle.then {", 1)[1].split("\n    }", 1)[0]
    assert "mask(" in fade_style and "smoothScrimBrush(" in fade_style, "Reuse the header style with a smooth tail mask"
    assert "from = Color.Black" in fade_style, "Start the below-tabs fade at full opacity"
    assert "to = Color.Black.copy(alpha = 0f)" in fade_style, "Fade the tail completely to transparent"
    assert "startFraction" not in fade_style and "endFraction" not in fade_style, "Fade across the tail, not a fraction of the header"
    foreground, fade = header.split("\n                if (!target) {", 1)
    assert re.search(r"ExpressiveHomeButtonGroup\([\s\S]*?\n\s*\)\n\s*\}\s*$", foreground), "Finish the controls column before adding the fade"
    assert ".onGloballyPositioned" in foreground and "topAppBarHeightPx = coordinates.size.height" in foreground
    assert ".onGloballyPositioned" not in fade and "topAppBarHeightPx" not in fade, "Do not include the fade in scrolling-content spacing"
    assert re.search(r"Spacer\(\s*modifier = Modifier\s*\.fillMaxWidth\(\)\s*\.height\(12.dp\)\s*\.hazeBlur\(", fade), "Keep the fade in a short 12dp strip below the tabs"
    assert "input = HazeInput.Sources(headerHazeState)" in fade and "style = headerFadeBlurStyle" in fade
    assert "mask(" not in header and "drawWithContent(" not in header, "Mask the blur, not the foreground controls"
    assert "HomeTopAppBar(navController)" in header and "ExpressiveHomeButtonGroup(" in header
    assert ".blur(" not in header, "Do not blur the foreground title or buttons"


if __name__ == "__main__":
    try:
        check_home_header_blur()
    except AssertionError as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("PASS: Home backdrop wiring, full tab blur and short below-tabs fade")
    print("VERDICT: PASS")
