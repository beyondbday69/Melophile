#!/usr/bin/env python3
"""Source contract for the artwork-led Home hero; not a screenshot test."""
from pathlib import Path
import struct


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
        "Res.drawable.home_birds_pill",
        "CircleShape",
        "SimpIcons.PlayArrow",
        'contentDescription = "Play Your Mix"',
        "onPlay: () -> Unit",
        "onOpenSettings: () -> Unit",
        "onOpenMenu: () -> Unit",
        "accountImageUrl: String?",
    ):
        assert expected in source, f"YourMixHero is missing {expected}"
    assert source.count("MixArtwork(") >= 4, "Keep the four reference artwork layers"
    assert "maxWidth >= 700.dp" in source, "Hero must adapt between compact and expanded layouts"


def check_reference_proportions():
    source = HERO.read_text()
    assert "private const val ReferenceWidth = 1520f" in source, "Scale from the reference's screen, not its tablet bezel"
    assert "private const val ReferenceHeight = 916f" in source, "Keep the reference landscape aspect ratio"
    assert "ReferenceHeight * referenceScale" in source, "Do not clamp or distort the landscape composition"
    assert "fontSize = (28f * referenceScale).coerceAtLeast(14f).sp" in source, "Match the reference caption size without making scaled text unreadable"
    assert '"Traveler, Water Houses"' in source
    assert "WindowInsets.statusBars" in source, "Keep real system-bar insets"
    assert 'text = "9:30"' not in source, "Do not paint fake system indicators"
    assert "role = Role.Button" in source and "enabled = enabled" in source
    for name, dimensions in {
        "home_birds_pill": (645, 673),
        "home_mountain_moon": (224, 224),
        "home_water_lilies": (288, 288),
        "home_ocean_wave": (697, 244),
    }.items():
        path = ROOT / f"composeApp/src/commonMain/composeResources/drawable/{name}.png"
        header = path.read_bytes()[:26]
        assert struct.unpack(">II", header[16:24]) == dimensions, f"{name} must use its tightly cropped reference bounds"
        assert header[25] == 6, f"{name} needs an alpha channel to avoid black rectangles and neighboring artwork"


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
    for check in (check_hero_component, check_reference_proportions, check_home_wiring):
        try:
            check()
            print(f"PASS: {check.__name__}")
        except (AssertionError, ValueError) as error:
            failures.append(check.__name__)
            print(f"FAIL: {check.__name__}: {error}")
    print("VERDICT: FAIL -- " + ", ".join(failures) if failures else "VERDICT: PASS")
    raise SystemExit(bool(failures))
