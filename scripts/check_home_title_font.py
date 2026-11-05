#!/usr/bin/env python3
"""Check Home's baked Google Sans Flex face; not an app screenshot or compiler test.

The face is a full fontTools 4.60.1 instance of google_sans_flex.ttf, with
wght=900, slnt=-10, wdth=151, opsz=144, GRAD=0, ROND=0. All glyphs and license
records are retained; family/style names and italic/bold metadata identify the cut.
"""
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui/screen/home/HomeScreen.kt"
FONT = ROOT / "composeApp/src/commonMain/composeResources/font/google_sans_flex_home_black_italic.ttf"


def check_home_title():
    source = SOURCE.read_text()
    toolbar = source.split("fun HomeTopAppBar(", 1)[1].split("fun AccountLayout(", 1)[0]
    for expected in (
        "Res.font.google_sans_flex_home_black_italic",
        "fontFamily = googleSansDisplay",
        "fontWeight = FontWeight.Black",
        "style = FontStyle.Italic",
        "fontStyle = FontStyle.Italic",
        "fontSynthesis = FontSynthesis.None",
        "text = stringResource(Res.string.home)",
    ):
        assert expected in toolbar, f"Home title must use {expected}"
    assert "rememberGoogleSansFlexDisplayFamily(" not in toolbar, "Home must not rely on runtime axes"


def check_font_face():
    data = FONT.read_bytes()
    count = struct.unpack_from(">H", data, 4)[0]
    tables = {}
    for index in range(count):
        tag, _, offset, length = struct.unpack_from(">4sIII", data, 12 + 16 * index)
        tables[tag] = data[offset:offset + length]
    assert b"fvar" not in tables and b"gvar" not in tables, "Expected a fully instanced font"
    assert struct.unpack_from(">H", tables[b"OS/2"], 4)[0] == 900, "Expected Black weight 900"
    assert struct.unpack_from(">i", tables[b"post"], 4)[0] / 65536 == -10, "Expected slant -10"
    assert struct.unpack_from(">H", tables[b"OS/2"], 62)[0] & 1, "Font must declare its italic style"
    names = tables[b"name"]
    _, count, strings = struct.unpack_from(">3H", names)
    values = []
    for index in range(count):
        platform, _, _, name_id, length, offset = struct.unpack_from(">6H", names, 6 + 12 * index)
        if platform in (0, 3) and name_id in (1, 16):
            values.append(names[strings + offset:strings + offset + length].decode("utf-16-be"))
    assert any("Google Sans Flex" in name for name in values), "Expected the Google Sans Flex family"


if __name__ == "__main__":
    for check in (check_home_title, check_font_face):
        check()
        print(f"PASS: {check.__name__}")
    print("VERDICT: PASS")
