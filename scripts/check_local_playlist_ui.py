#!/usr/bin/env python3
"""Focused source guards for playlist UI reuse; not a compiler or screenshot test."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
UI = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui"
LOCAL = (UI / "screen/library/LocalPlaylistScreen.kt").read_text()
ONLINE = (UI / "screen/other/PlaylistScreen.kt").read_text()
SHARED = (UI / "component/expressive/PlaylistHeaderButtons.kt").read_text()


def check_shared_controls():
    for name in (
        "PlaylistHeaderIconButton",
        "PlaylistHeaderGroupButton",
        "PlaylistHeaderDownloadButton",
        "PlaylistHeaderActions",
    ):
        assert f"internal fun {name}(" in SHARED, f"{name} must be shared"
        for screen in (LOCAL, ONLINE):
            assert f"import com.maxrave.simpmusic.ui.component.expressive.{name}" in screen
            assert f"private fun {name}(" not in screen
    assert "ExpressiveTopBar" not in LOCAL
    assert "LocalPlaylistHeaderActions(" not in LOCAL


def check_song_rows():
    assert "LocalPlaylistTrackItem(" not in LOCAL
    assert LOCAL.count("SongFullWidthItems(") == 2, "Reuse the online row for paging and search"
    assert "songEntity = item" in LOCAL and "songEntity = song" in LOCAL
    assert LOCAL.count("forceDark = false") >= 2
    for callback in ("onClickListener", "onMoreClickListener", "onAddToQueue", "onLongClick", "onSelectToggle"):
        assert LOCAL.count(f"{callback} =") >= 2, callback
    assert "shouldShowDragHandle = changingOrder" in LOCAL
    assert "onMoreClickListener = if (changingOrder) null" in LOCAL
    assert "onAddToQueue = if (changingOrder) null" in LOCAL
    assert "onLongClick = if (changingOrder || selectionState.isActive) null" in LOCAL


def check_layout():
    for screen in (LOCAL, ONLINE):
        assert "Column(Modifier.padding(horizontal = 32.dp))" in screen
        assert ".height((screenInfo.hDP / 2).dp)" in screen
        assert ".height((screenInfo.hDP * 0.35f).dp)" in screen
        assert ".size(280.dp)" in screen
        assert ".basicMarquee(" in screen and "MarqueeAnimationMode.Immediately" in screen
    assert "visible = shouldHideTopBar && !showSearchBar && !selectionState.isActive" in LOCAL
    assert ".height(50.dp)" not in LOCAL and ".height(50.dp)" not in ONLINE, "Do not clip the search field"
    assert LOCAL.count("PlaylistHeaderIconButton(") >= 5, "Expanded, collapsed and search controls"


def check_local_behavior():
    for preserved in (
        "viewModel.searchResults.collectAsStateWithLifecycle()",
        "viewModel.setSearchQuery(it)",
        "BackHandler(enabled = showSearchBar)",
        "searchFocusRequester.requestFocus()",
        "viewModel.changeLocalPlaylistItemPosition(from - 1, to - 1)",
        "trackPagingItems.refresh()",
        "index + 1,",
        "LocalPlaylistUIEvent.PlayClick",
        "LocalPlaylistUIEvent.ShuffleClick",
        "LocalPlaylistUIEvent.ChangeFilter(it)",
        "viewModel.downloadFullPlaylist()",
        "LocalPlaylistBottomSheet(",
        "PlaylistCoverCustomizerSheet(",
        "viewModel.addSuggestTrackToListTrack(track)",
        "viewModel.updateListTrackSynced(uiState.id)",
        "selectionViewModel.removeFromLocalPlaylist(uiState.id, selectedIds)",
    ):
        assert preserved in LOCAL, f"Lost local behavior: {preserved}"
    search = LOCAL.index("val searchFocusRequester")
    selection = LOCAL.index("SongSelectionTopAppBar(")
    assert selection > search, "Selection toolbar must render above search"
    assert "searchResults.map { it.first.videoId }" in LOCAL
    assert "trackPagingItems.peek(it)?.first?.videoId" in LOCAL, "Do not load all pages for selection"
    assert len(re.findall(r"item\(contentType = \"header\"\)", LOCAL)) == 1


if __name__ == "__main__":
    checks = (check_shared_controls, check_song_rows, check_layout, check_local_behavior)
    for check in checks:
        check()
        print(f"PASS: {check.__name__}")
    print(f"{len(checks)} focused static checks passed.")
    print("VERDICT: PASS")
