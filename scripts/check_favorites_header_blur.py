#!/usr/bin/env python3
"""Focused Favorites backdrop/source guards, not a compiler or rendered UI test."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/library/LibraryDynamicPlaylistScreen.kt"


def check_favorites_header_blur():
    source = SOURCE.read_text()
    assert "val favoriteHazeState = rememberHazeState()" in source, "Favorites needs a remembered scrolling backdrop"
    list_layout = source.split("    LazyColumn(", 1)[1].split("        val type = playlistType", 1)[0]
    assert "if (isFavorite) Modifier.hazeSource(favoriteHazeState) else Modifier" in list_layout, "Capture only Favorites, not other dynamic lists"
    assert ".background(pageBg)" in list_layout and "contentPadding = innerPadding" in list_layout, "Preserve the list's background and spacing"
    assert list_layout.index("hazeSource(") < list_layout.index(".background(pageBg)"), "Capture the painted list background as well as its contents"
    overlay = source.split("    // Keep the Favorites backdrop", 1)[1].split("/**", 1)[0]
    call, controls = overlay.split("    Column(", 1)
    assert "if (isFavorite)" in call and "FavoritesHeaderBackdrop(" in call
    assert "hazeState = favoriteHazeState" in call and "visible = showCollapsedBar" in call
    assert "containerColor = pageBg" in call
    assert "AnimatedVisibility(" not in call, "Do not attach/detach or slide the blur with the toolbar"
    favorite_bar = controls.split("FavoritesCollapsedTopAppBar(", 1)[1].split("isFollowed ->", 1)[0]
    assert "containerColor = Color.Transparent" in favorite_bar, "An opaque Favorites toolbar would hide the blur"
    for other in ("FollowedCollapsedTopAppBar(", "DownloadedCollapsedTopAppBar("):
        color = re.search(r"containerColor = (\w+)", controls.split(other, 1)[1])
        assert color and color.group(1) == "pageBg", "Keep other toolbars opaque"
    assert "visible = showCollapsedBar" in controls, "Preserve the existing toolbar visibility animation"
    assert "!selectionState.isActive" in source and "!(showSearchBar && lazyState.firstVisibleItemIndex == 0)" in source
    assert "48.dp.roundToPx()" in source, "Preserve the existing collapse threshold"

    backdrop = source.split("private fun FavoritesHeaderBackdrop(", 1)[1].split("private fun FavoritesCollapsedTopAppBar(", 1)[0]
    for expected in (
        "targetValue = if (visible) 1f else 0f",
        "animationSpec = tween(300)",
        "val headerBlurAlpha = animateFloatAsState(",
        "val headerBlurStyle = remember(containerColor, headerBlurMask) {",
        "val headerFadeHeight = 32.dp",
        "headerFadeHeight.roundToPx().toFloat()",
        "object : ShaderBrush()",
        "override fun createShader(size: Size): Shader",
        "smoothScrimBrush(",
        "from = Color.Black",
        "to = Color.Black.copy(alpha = 0f)",
        "startY = (size.height - headerFadeHeightPx).coerceAtLeast(0f)",
        "endY = size.height",
        "blurEnabled(true)",
        "blurRadius(24.dp)",
        "backgroundColor(containerColor)",
        "HazeColorEffect.tint(containerColor.copy(alpha = 0.2f))",
        "colorEffects(listOf(tint))",
        "fallbackColorEffect(tint)",
        "mask(headerBlurMask)",
        "alpha(headerBlurAlpha.value)",
        "input = HazeInput.Sources(hazeState)",
        "performanceMode = HazePerformanceMode.Quality",
        ".windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))",
        ".height(TopAppBarDefaults.TopAppBarExpandedHeight + headerFadeHeight)",
    ):
        assert expected in backdrop, f"Favorites must match Home's stable effect: {expected}"
    assert backdrop.count(".hazeBlur(") == 1
    assert backdrop.index(".hazeBlur(") < backdrop.index(".windowInsetsPadding("), "Blur must include the fixed status-bar space"
    assert "AnimatedVisibility(" not in backdrop and "onGloballyPositioned" not in backdrop, "Backdrop bounds must not follow toolbar animation or change list padding"
    assert ".blur(" not in source, "Do not blur the text or buttons"


if __name__ == "__main__":
    try:
        check_favorites_header_blur()
    except AssertionError as error:
        print(f"VERDICT: FAIL -- {error}")
        raise SystemExit(1)
    print("PASS: Favorites-only persistent blur, transparent controls, stable insets and 32dp fade")
    print("VERDICT: PASS")
