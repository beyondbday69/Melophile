#!/usr/bin/env python3
"""Source contract for the artwork-led Home hero; not a screenshot test."""
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
HOME = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"
HERO = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/YourMixHero.kt"


def check_hero_component():
    assert HERO.exists(), "Add an isolated YourMixHero composable"
    source = HERO.read_text()
    for expected in (
        "fun YourMixHero(",
        "BoxWithConstraints(",
        "Color.Black",
        "OrganicArtworkShape",
        "CircleShape",
        "SimpIcons.PlayArrow",
        'contentDescription = "Play Your Mix"',
        "onPlay: () -> Unit",
        "onOpenSettings: () -> Unit",
        "onOpenMenu: () -> Unit",
        "accountImageUrl: String?",
        "artworkUrls: List<String>",
    ):
        assert expected in source, f"YourMixHero is missing {expected}"
    assert source.count("MixArtwork(") >= 4, "Use one organic hero image and at least two circular accents"
    assert "maxWidth >= 700.dp" in source, "Hero must adapt between compact and expanded layouts"


def check_home_wiring():
    source = HOME.read_text()
    screen = source.split("fun HomeScreen(", 1)[1].split("fun HomeTopAppBar(", 1)[0]
    for expected in (
        "YourMixHero(",
        "heroContent",
        "heroContent.toTrack()",
        "addThumbnails()",
        'playlistId = "RDAMVM${heroContent.videoId}"',
        "PlaylistType.RADIO",
        "Config.SONG_CLICK",
        "navController.navigate(SettingsDestination)",
    ):
        assert expected in screen, f"HomeScreen hero wiring is missing {expected}"
    assert "playEnabled = heroContent != null" in screen, "Disable hero playback without a valid seed"
    assert "sharedViewModel.onPlayPause()" not in screen, "Do not call a nonexistent playback fallback"


if __name__ == "__main__":
    failures = []
    for check in (check_hero_component, check_home_wiring):
        try:
            check()
            print(f"PASS: {check.__name__}")
        except (AssertionError, ValueError) as error:
            failures.append(check.__name__)
            print(f"FAIL: {check.__name__}: {error}")
    print("VERDICT: FAIL -- " + ", ".join(failures) if failures else "VERDICT: PASS")
    raise SystemExit(bool(failures))
