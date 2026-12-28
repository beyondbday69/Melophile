#!/usr/bin/env python3
"""Check Home upper-right header buttons matching playlist header button group."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
HOME = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"
LISTEN = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/component/ListenTogetherIconButton.kt"


def check_home_header_buttons():
    source = HOME.read_text()
    bar = source.split("fun HomeTopAppBar(", 1)[1].split("fun QuickPicks(", 1)[0]

    # Check title autoSize and single-line overflow guard
    assert "autoSize = TextAutoSize.StepBased" in bar, "Title must use TextAutoSize.StepBased to fit on narrow screens"
    assert "maxFontSize = headingStyle.fontSize" in bar, "Respect the Home heading size"
    assert "maxLines = 1" in bar, "Title must be single-line to avoid vertical growth"
    assert "softWrap = false" in bar, "Title must disable soft wrapping to enable width-overflow autosizing"
    assert "overflow = TextOverflow.Clip" in bar, "Title must use TextOverflow.Clip so autosizer accurately checks width overflow"
    assert "title = {" in bar and "actions = {" in bar, "Let Material size the title around actions"

    # Check button group arrangement
    assert "horizontalArrangement = Arrangement.spacedBy(4.dp)" in bar, "Buttons must use 4dp gap"
    assert "RippleIconButton" not in bar, "Circular 38dp controls must be replaced"
    assert "CircleShape" not in bar, "Circular surfaces must be replaced by tonal segment buttons"

    # Check the 4 buttons and their order/caps/destinations
    for expected in (
        'contentDescription = "Notifications"',
        'navController.navigate(NotificationDestination)',
        'isFirst = true',
        'isLast = false',
        'SimpIcons.Notifications',
        'contentDescription = "History"',
        'navController.navigate(RecentlySongsDestination)',
        'SimpIcons.History',
        'navController.navigate(ListenTogetherDestination)',
        'ListenTogetherIconButton(',
        'contentDescription = "Settings"',
        'navController.navigate(SettingsDestination)',
        'isLast = true',
        'SimpIcons.Settings',
    ):
        assert expected in bar, f"HomeTopAppBar missing {expected}"

    # Verify order of buttons in the bar
    pos_notif = bar.find("SimpIcons.Notifications")
    pos_hist = bar.find("SimpIcons.History")
    pos_listen = bar.find("ListenTogetherIconButton")
    pos_sett = bar.find("SimpIcons.Settings")
    assert 0 < pos_notif < pos_hist < pos_listen < pos_sett, "Button order must be Notifications, History, Listen Together, Settings"

    # Check 22dp icons
    assert bar.count("modifier = Modifier.size(22.dp)") == 3, "Direct icon buttons must use 22dp icons"


def check_listen_together_button():
    source = LISTEN.read_text()
    assert "koinInject<ListenTogetherRepository>()" in source, "Must retain repository injection"
    assert "room by repository.room.collectAsStateWithLifecycle()" in source, "Must retain room collection"
    assert "PlaylistHeaderGroupButton(" in source, "Must reuse PlaylistHeaderGroupButton"
    assert "RippleIconButton" not in source, "Must not use RippleIconButton"
    assert re.search(r"(?<!ListenTogether)IconButton\(", source) is None, "Must not nest clickable buttons"
    assert "contentDescription = \"Listen Together\"" in source, "Must have accessibility description"
    assert "modifier = Modifier.size(22.dp)" in source, "Icon must be 22dp"
    assert "SimpIcons.Groups" in source
    assert "room.inRoom" in source, "Must retain live room check"
    assert "MaterialTheme.colorScheme.error" in source, "Must retain badge error dot"


if __name__ == "__main__":
    check_home_header_buttons()
    print("PASS: check_home_header_buttons")
    check_listen_together_button()
    print("PASS: check_listen_together_button")
    print("VERDICT: PASS")
