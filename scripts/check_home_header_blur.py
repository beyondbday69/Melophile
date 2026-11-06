#!/usr/bin/env python3
"""Check Home's backdrop wiring and style, not compiler or rendered output."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"


def check_home_header_blur():
    source = SOURCE.read_text()
    screen = source.split("fun HomeScreen(", 1)[1].split("fun HomeTopAppBar(", 1)[0]
    assert "AnimatedContent(" not in screen, "Keep one persistent header instead of crossfading duplicate blur/control trees"
    content, header = screen.split("        // Persistent header backdrop", 1)

    assert "val headerHazeState = rememberHazeState()" in content, "Home needs a remembered backdrop"
    assert "Modifier.hazeSource(headerHazeState)" in content, "Capture the scrolling content"
    assert "hazeSource(" not in header, "Do not capture the header into its own backdrop"
    assert "Modifier.background(pageBackground)" not in header, "Scrolled header must not paint an opaque background"
    assert "val isHeaderScrolled by remember(scrollState)" in content
    assert "scrollState.firstVisibleItemIndex != 0 || scrollState.firstVisibleItemScrollOffset != 0" in content
    assert "targetValue = if (isHeaderScrolled) 1f else 0f" in content, "Keep the backdrop clear at the top"
    assert "animationSpec = tween(300)" in content, "Fade the effect, not the header controls"
    assert "if (" not in header, "Do not attach/detach the blur or resize its tail at the scroll boundary"
    assert "input = HazeInput.Sources(headerHazeState)" in header
    assert "style = headerBlurStyle" in header
    assert header.count(".hazeBlur(") == 1, "Use one continuous blur surface, not separately clipped header and tail renderers"
    assert "performanceMode = HazePerformanceMode.Quality" in header, "Keep draw-time mask pixels aligned with the full-resolution backdrop"

    remembered_style = "val headerBlurStyle = remember(pageBackground, headerBlurMask) {"
    assert remembered_style in content, "Keep stable style identity across animation frames"
    style = content.split(remembered_style, 1)[1].split("\n    }", 1)[0]
    assert "HazeBlurStyle {" in style, "Reuse the style while its renderer observes changing opacity"
    assert "blurEnabled(true)" in style, "Enable real blur, including supported older Android paths"
    radius = re.search(r"blurRadius\(([\d.]+)\.dp\)", style)
    assert radius and float(radius.group(1)) == 24, "Preserve the 24dp backdrop blur"
    tint = re.search(r"HazeColorEffect.tint\(pageBackground.copy\(alpha = ([\d.]+)f\)\)", style)
    assert tint and float(tint.group(1)) == 0.2, "Preserve the 20% translucent tint in light and dark themes"
    assert "colorEffects(listOf(tint))" in style
    assert "fallbackColorEffect(tint)" in style, "Fallback must also remain translucent"
    assert "mask(headerBlurMask)" in style, "Fade the complete continuous backdrop, not the foreground controls"
    assert "alpha(headerBlurAlpha.value)" in style, "Read animated opacity inside the remembered style, not the composition"
    assert "val headerBlurAlpha = animateFloatAsState(" in content, "Retain the animation State for draw-time observation"
    assert "val headerFadeHeight = 32.dp" in content, "Give the below-tabs gradient a full 32dp transition"
    assert "headerFadeHeight.roundToPx().toFloat()" in content, "Match the mask length to the measured decorative tail at every density"
    mask = content.split("val headerBlurMask = remember(headerFadeHeightPx) {", 1)[1].split("val headerBlurStyle = remember(", 1)[0]
    assert "object : ShaderBrush()" in mask and "override fun createShader(size: Size): Shader" in mask, "Derive the gradient from actual draw-time bounds"
    assert "smoothScrimBrush(" in mask and "from = Color.Black" in mask, "Keep full opacity through the tabs using the existing smooth gradient"
    assert "to = Color.Black.copy(alpha = 0f)" in mask, "Fade the backdrop completely to transparent"
    assert "startY = (size.height - headerFadeHeightPx).coerceAtLeast(0f)" in mask and "endY = size.height" in mask, "Start the fade at the tab strip's bottom, not inside the header"
    assert "topAppBarHeightPx" not in mask and "startFraction" not in mask, "Do not let stale layout state or a fixed fraction move the fade into animated tabs"
    foreground, fade = header.split("// Extend the same backdrop", 1)
    assert re.search(r"Column\(\s*modifier = Modifier\s*\.align\(Alignment.TopCenter\)\s*\.hazeBlur\(", foreground), "Blur the persistent outer backdrop spanning both the controls and tail"
    assert re.search(r"ExpressiveHomeButtonGroup\([\s\S]*?\n\s*\)\n\s*\}\s*$", foreground), "Finish the controls column before adding the fade"
    assert ".onGloballyPositioned" in foreground and "topAppBarHeightPx = coordinates.size.height" in foreground
    assert foreground.count("AnimatedVisibility(") == 1, "Only the title row may collapse; never animate the status-bar inset"
    assert ".windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))" in foreground
    assert foreground.index(".windowInsetsPadding(") < foreground.index("AnimatedVisibility("), "Keep the status-bar inset outside collapsing content"
    assert "visible = !isScrollingUp" not in foreground, "Do not swap the status-bar inset between animated siblings"
    assert ".onGloballyPositioned" not in fade and "topAppBarHeightPx" not in fade, "Do not include the fade in scrolling-content spacing"
    assert re.search(r"Spacer\(\s*modifier = Modifier\s*\.fillMaxWidth\(\)\s*\.height\(headerFadeHeight\)", fade), "Extend the single backdrop below the tabs by the gradient height"
    assert "hazeBlur(" not in fade, "The decorative tail must not create a second renderer boundary"
    assert "mask(" not in header and "drawWithContent(" not in header, "Mask the blur, not the foreground controls"
    assert "HomeTopAppBar(navController)" in header and "ExpressiveHomeButtonGroup(" in header
    assert ".blur(" not in header, "Do not blur the foreground title or buttons"


if __name__ == "__main__":
    try:
        check_home_header_blur()
    except AssertionError as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("PASS: Home keeps one persistent blur, stable status-bar spacing and a draw-time 32dp gradient")
    print("VERDICT: PASS")
