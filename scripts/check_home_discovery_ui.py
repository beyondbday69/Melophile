#!/usr/bin/env python3
"""Home redesign source guard. Not a compiler, screenshot, or device test."""
from pathlib import Path
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
UI = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui"
home = (UI / "screen/home/HomeScreen.kt").read_text()
adapters = (UI / "component/AdapterItems.kt").read_text()
filters = (UI / "component/ExpressiveHomeButtonGroup.kt").read_text()
shimmer = (UI / "component/Shimmer.kt").read_text()


def test_discovery_order():
    feed = home.split("LazyColumn(", 1)[1].split("// Persistent header backdrop", 1)[0]
    assert 'item(key = "home_intro")' in feed, "Keep greeting/Quick Picks separate from API shelf order"
    assert "recommendations.take(3)" in feed and "recommendations.drop(3)" in feed, "Keep every recommendation around the discovery sections"
    assert feed.index("recommendations.take(3)") < feed.index("itemsIndexed(newRelease") < feed.index("MoodMomentAndGenre(") < feed.index("recommendations.drop(3)")
    assert "if (homeListState == ListState.PAGINATION_EXHAUST)" not in feed, "Discovery must not wait for an infinite recommendation feed to end"
    assert "homeListState == ListState.PAGINATING" in feed
    assert "if (regionChart != null || chart != null || chartLoading)" in feed, "Keep country recovery controls after a chart request fails"
    assert "contents = quickPicksShelves.flatMap { it.contents }" in home, "Do not discard repeated Quick Picks shelves"
    assert "OfflineErrorState(" in home and "onOpenDownloaded" in home and "onRetry = onRefresh" in home


def test_quick_picks():
    picks = home.split("fun QuickPicks(", 1)[1].split("fun MoodMomentAndGenre(", 1)[0]
    assert "HorizontalPager(" in picks, "Quick Picks needs a real two-column paged layout"
    assert "filterNotNull()" in picks and "chunked(columns * 4)" in picks, "Reach every real pick, including the partial last page"
    assert "if (maxWidth >= 600.dp) 4 else 2" in picks, "Use the available width, not portrait/landscape orientation"
    assert "home_previous_quick_picks" in picks and "home_next_quick_picks" in picks
    assert "animateScrollToPage" in picks and "pagerState.currentPage" in picks
    assert "Config.SONG_CLICK" in picks and 'playlistId = "RDAMVM${it.videoId}"' in picks and "PlaylistType.RADIO" in picks
    assert "track = it.toTrack()" in picks and "bottomSheetShow = true" in picks
    assert "art.dropLast(1)" not in home, "Do not silently remove a real credited artist"
    tile = adapters.split("fun QuickPicksItem(", 1)[1].split("fun HomeItemSong(", 1)[0]
    assert "surfaceContainerHigh" in tile and "maxLines = 2" in tile
    assert "Role.Button" in tile and "onLongClick = onLongClick" in tile
    assert "fontScale" in tile and "TextOverflow.Ellipsis" in tile
    assert "contentDescription = null" in tile, "Artwork must not repeat a generic description in accessibility"
    resources = ET.parse(ROOT / "composeApp/src/commonMain/composeResources/values/strings.xml")
    for name in ("home_previous_quick_picks", "home_next_quick_picks"):
        assert resources.find(f"./string[@name='{name}']") is not None


def test_material_filters_and_shelves():
    group = filters.split("fun ExpressiveHomeButtonGroup(", 1)[1]
    assert "FilterChip(" in group and "selected = isSelected" in group
    assert "if (isSelected && category.param != null) null else category.param" in group
    assert "isSelected && isLoading" in group and "CircularProgressIndicator(" in group
    assert "graphicsLayer" not in group and "appAccent" not in group, "Use native M3 states instead of custom red press animations"
    shelf = adapters.split("fun HomeItem(", 1)[1].split("fun HomeContentCard(", 1)[0]
    assert "BoxWithConstraints(" in shelf and "fillMaxWidth = true" in shelf
    assert "contentPadding = PaddingValues(horizontal = 6.dp)" in shelf
    assert "HomeContentCard(" in shelf and "navigateToMoreEndpoint" in shelf and "ArtistDestination(" in shelf
    assert "track = it.toTrack()" in shelf and "bottomSheetShow = true" in shelf
    for caption in ("let_s_start_with_a_radio", "let_s_pick_a_playlist_for_you", "what_is_best_choice_today"):
        assert f"stringResource(Res.string.{caption}).uppercase()" not in home


def test_loading_layout():
    loading = shimmer.split("fun QuickPicksShimmer()", 1)[1].split("fun HomeShimmer()", 1)[0]
    assert "BoxWithConstraints(" in loading and "if (maxWidth >= 600.dp) 4 else 2" in loading
    assert "repeat(4)" in loading and "repeat(columns)" in loading, "Loading must match the new tile grid"


if __name__ == "__main__":
    failed = []
    for test in (test_discovery_order, test_quick_picks, test_material_filters_and_shelves, test_loading_layout):
        try:
            test()
            print(f"PASS: {test.__name__}")
        except (AssertionError, ValueError) as error:
            failed.append(test.__name__)
            print(f"FAIL: {test.__name__}: {error}")
    print("VERDICT: FAIL -- " + ", ".join(failed) if failed else "VERDICT: PASS")
    raise SystemExit(bool(failed))
