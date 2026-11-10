#!/usr/bin/env python3
"""Source contract for the artwork-led Home hero; not a screenshot test."""
from pathlib import Path
import re


ROOT = Path(__file__).resolve().parents[1]
HOME = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"
HERO = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/YourMixHero.kt"
HOME_VIEW_MODEL = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/viewModel/HomeViewModel.kt"
VIEW_MODEL_MODULE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/di/ViewModelModule.kt"


def check_hero_component():
    assert HERO.exists(), "Add an isolated YourMixHero composable"
    source = HERO.read_text()
    for expected in (
        "fun YourMixHero(",
        "BoxWithConstraints(",
        "Color.Black",
        "artworkUrls: List<String>",
        "CircleShape",
        "SimpIcons.PlayArrow",
        'contentDescription = "Play Your Mix"',
        "onPlay: () -> Unit",
        "onOpenSettings: () -> Unit",
        "onOpenMenu: () -> Unit",
        "accountImageUrl: String?",
    ):
        assert expected in source, f"YourMixHero is missing {expected}"
    assert source.count("MixArtwork(") >= 4, "Keep four recent-song artwork layers"
    assert "maxWidth >= 700.dp" in source, "Hero must adapt between compact and expanded layouts"
    assert "clipToBounds()" in source, "Clip the lower artwork dome so it cannot cover the recommendation feed"


def check_reference_proportions():
    source = HERO.read_text()
    assert "private const val ReferenceWidth = 1520f" in source, "Scale from the reference's screen, not its tablet bezel"
    assert "private const val ReferenceHeight = 916f" in source, "Keep the reference landscape aspect ratio"
    assert "ReferenceHeight * referenceScale" in source, "Do not clamp or distort the landscape composition"
    assert "fontSize = (28f * referenceScale).coerceAtLeast(14f).sp" in source, "Match the reference caption size without making scaled text unreadable"
    assert "subtitle: String" in source, "The hero subtitle must come from real recent-song metadata"
    assert "WindowInsets.statusBars" in source, "Keep real system-bar insets"
    assert 'text = "9:30"' not in source, "Do not paint fake system indicators"
    assert "role = Role.Button" in source and "enabled = enabled" in source
    assert "AsyncImage(" in source and "ImageRequest" in source, "Artwork must load recent-song thumbnail URLs"
    for name in ("home_birds_pill", "home_mountain_moon", "home_water_lilies", "home_ocean_wave", "home_avatar_default"):
        path = ROOT / f"composeApp/src/commonMain/composeResources/drawable/{name}.png"
        assert not path.exists(), f"Remove bundled decorative photo {name}"
        assert name not in source, f"YourMixHero must not reference bundled decorative photo {name}"
    assert "SimpIcons.AccountCircle" in source, "Use a neutral account icon when no real profile image exists"


def check_recent_song_wiring():
    hero = HERO.read_text()
    home = HOME.read_text()
    view_model = HOME_VIEW_MODEL.read_text()
    module = VIEW_MODEL_MODULE.read_text()
    assert "private val songRepository: SongRepository" in view_model
    assert re.search(r"songRepository\s*\.getRecentSong\(20, 0\)", view_model)
    assert "it.inLibrary != Config.REMOVED_SONG_DATE_TIME" in view_model
    assert ".take(4)" in view_model
    assert "val recentSongs: StateFlow<List<SongEntity>>" in view_model
    assert "val recentSongs by viewModel.recentSongs.collectAsStateWithLifecycle()" in home
    assert "val nowPlayingState by sharedViewModel.nowPlayingState.collectAsStateWithLifecycle()" in home
    assert "LaunchedEffect(nowPlayingState?.songEntity?.videoId)" in home
    assert "LifecycleEventEffect(Lifecycle.Event.ON_RESUME)" in home
    assert re.search(r"recentSongs\s*\.mapNotNull", home)
    assert "artworkUrls = heroArtworkUrls" in home
    assert "subtitle = heroSubtitle" in home
    home_registration = module.split("viewModel {\n            HomeViewModel(", 1)[1].split("            )", 1)[0]
    assert home_registration.count("get(),") == 3, "Inject SongRepository into HomeViewModel"
    assert "drawable: DrawableResource" not in hero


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
    for check in (check_hero_component, check_reference_proportions, check_recent_song_wiring, check_home_wiring):
        try:
            check()
            print(f"PASS: {check.__name__}")
        except (AssertionError, ValueError) as error:
            failures.append(check.__name__)
            print(f"FAIL: {check.__name__}: {error}")
    print("VERDICT: FAIL -- " + ", ".join(failures) if failures else "VERDICT: PASS")
    raise SystemExit(bool(failures))
