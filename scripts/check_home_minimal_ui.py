#!/usr/bin/env python3
"""Source guard for Home minimal visual cleanup.

Verifies:
1. ExpressiveHomeButtonGroup uses native M3 FilterChip with all 11 categories,
   toggle logic, loading feedback, and no gratuitous spring/corner-morphing animations.
2. Flat sections without card Surface containers in AccountLayout, QuickPicks, and Chart.
3. Removal of decorative uppercase intro captions.
4. Consistent 18sp typo().titleMedium section headings across HomeItem, QuickPicks, MoodMomentAndGenre, ChartTitle, ChartData.
5. Preservation of HomeTopAppBar (4 playlist-style buttons, room badge, auto-fitting Home title).
"""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
HOME = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"
BUTTONS = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/component/ExpressiveHomeButtonGroup.kt"
ADAPTERS = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/component/AdapterItems.kt"


def check_filter_chips():
    src = BUTTONS.read_text()
    assert "FilterChip(" in src, "Must use native M3 FilterChip"
    assert "FilterChipDefaults" in src, "Must use FilterChipDefaults for icon sizing"
    assert "CircularProgressIndicator" in src, "Must retain loading indicator"
    assert "SimpIcons.Check" in src, "Must retain checkmark for selected state"
    assert "scrollState: ScrollState" in src, "Must preserve scrollState"
    assert "Arrangement.spacedBy(8.dp)" in src, "Must use standard M3 chip spacing"

    # Verify no gratuitous spring physics or shape animations
    assert "overshootSpring" not in src, "Must remove spring overshoot physics"
    assert "targetScale" not in src, "Must remove custom scale animation"
    assert "animateDpAsState" not in src, "Must remove custom corner morphing"

    # Verify all 11 categories in exact order
    categories = [
        "all", "relax", "sleep", "energize", "sad", "romance",
        "feel_good", "workout", "party", "commute", "focus"
    ]
    for cat in categories:
        assert f'HomeMoodCategory("{cat}"' in src, f"Missing category: {cat}"

    # Verify toggle behavior
    assert "if (isSelected && category.param != null) null else category.param" in src, "Must preserve category toggle logic"


def check_home_sections():
    src = HOME.read_text()

    # 1. No card Surface shells around AccountLayout, QuickPicks, or Chart
    account_block = src.split("fun AccountLayout(", 1)[1].split("\n@ExperimentalFoundationApi", 1)[0]
    assert "Surface(" not in account_block, "AccountLayout must be flattened (no card Surface container)"

    quickpicks_block = src.split("fun QuickPicks(", 1)[1].split("\n@Composable\nfun MoodMomentAndGenre(", 1)[0]
    assert "Surface(" not in quickpicks_block, "QuickPicks must be flattened (no card Surface container)"

    # Check chart wrapper inside HomeScreen LazyColumn
    chart_item_block = src.split("homeListState == ListState.PAGINATION_EXHAUST", 1)[1].split("item {\n                            EndOfPage()", 1)[0]
    assert "Surface(" not in chart_item_block, "Chart wrapper in feed must be flattened (no card Surface container)"

    # 2. No decorative uppercase captions
    for caption_key in ["let_s_start_with_a_radio", "let_s_pick_a_playlist_for_you", "what_is_best_choice_today"]:
        assert f"Res.string.{caption_key}).uppercase()" not in src, f"Decorative uppercase caption {caption_key} must be removed"

    # 3. Consistent titleMedium section headings (calmer 18sp rather than 20sp headlineMedium or 25sp titleLarge)
    assert "typo().titleMedium" in quickpicks_block, "QuickPicks heading must use typo().titleMedium"
    assert "headlineMedium" not in quickpicks_block, "QuickPicks heading must not use headlineMedium"
    assert "titleLarge" not in quickpicks_block, "QuickPicks heading must not use titleLarge"

    mood_block = src.split("fun MoodMomentAndGenre(", 1)[1].split("\n@Composable\nfun ChartTitle(", 1)[0]
    assert "typo().titleMedium" in mood_block, "MoodMomentAndGenre headings must use typo().titleMedium"
    assert "headlineMedium" not in mood_block, "MoodMomentAndGenre headings must not use headlineMedium"
    assert "titleLarge" not in mood_block, "MoodMomentAndGenre headings must not use titleLarge"

    chart_title_block = src.split("fun ChartTitle(", 1)[1].split("\n@Composable\nfun ChartData(", 1)[0]
    assert "typo().titleMedium" in chart_title_block, "ChartTitle must use typo().titleMedium"
    assert "headlineMedium" not in chart_title_block, "ChartTitle must not use headlineMedium"
    assert "titleLarge" not in chart_title_block, "ChartTitle must not use titleLarge"

    chart_data_block = src.split("fun ChartData(", 1)[1].split("\n}", 1)[0]
    assert "typo().titleMedium" in chart_data_block, "ChartData headings must use typo().titleMedium"
    assert "headlineMedium" not in chart_data_block, "ChartData headings must not use headlineMedium"
    assert "titleLarge" not in chart_data_block, "ChartData headings must not use titleLarge"

    # 4. Preserve HomeTopAppBar intact
    app_bar = src.split("fun HomeTopAppBar(", 1)[1].split("fun AccountLayout(", 1)[0]
    assert "autoSize = TextAutoSize.StepBased" in app_bar, "HomeTopAppBar autoSize title must be preserved"
    assert "horizontalArrangement = Arrangement.spacedBy(4.dp)" in app_bar, "HomeTopAppBar 4dp button gap must be preserved"
    assert "ListenTogetherIconButton(" in app_bar, "ListenTogetherIconButton must be preserved"


def check_adapter_home_item():
    src = ADAPTERS.read_text()
    home_item = src.split("fun HomeItem(", 1)[1].split("\n@Composable\nfun HomeContentCard(", 1)[0]

    # Heading must use typo().titleMedium
    assert "typo().titleMedium" in home_item, "HomeItem title must use typo().titleMedium"
    assert "headlineMedium" not in home_item, "HomeItem title must not use headlineMedium"
    assert "titleLarge" not in home_item, "HomeItem title must not use titleLarge"

    # Data subtitle must be preserved
    assert "data.subtitle" in home_item, "HomeItem must preserve data.subtitle"

    # Start alignment must not hardcode start padding when thumbnail is absent
    assert ".padding(start = 10.dp)" not in home_item, "Must not hardcode 10dp start padding on title column"
    assert "Spacer(modifier = Modifier.width(10.dp))" in home_item, "Must use Spacer next to avatar for clean start alignment"


if __name__ == "__main__":
    check_filter_chips()
    print("PASS: check_filter_chips")
    check_home_sections()
    print("PASS: check_home_sections")
    check_adapter_home_item()
    print("PASS: check_adapter_home_item")
    print("VERDICT: PASS")
