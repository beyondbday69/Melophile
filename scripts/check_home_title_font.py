#!/usr/bin/env python3
"""Check the shared Home and Library heading style and its bundled font."""
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
COMMON = ROOT / "composeApp/src/commonMain"
UI = COMMON / "kotlin/com/maxrave/simpmusic/ui"
FONT = COMMON / "composeResources/font/plus_jakarta_sans_extrabold.ttf"


def check_heading_style():
    theme = (UI / "theme/Typo.kt").read_text()
    style = theme.split("displaySmall =", 1)[1].split("),", 1)[0]
    assert "fontSize = 30.sp" in style
    assert "fontWeight = FontWeight.ExtraBold" in style
    assert "fontFamily = fontFamily" in style
    assert "FontStyle.Italic" not in style
    assert "Font(Res.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold, FontStyle.Normal)" in theme
    for name in ("Home", "Library"):
        source = (UI / f"screen/{name.lower()}/{name}Screen.kt").read_text()
        title = source.split(f"text = stringResource(Res.string.{name.lower()}),", 1)[1]
        if name == "Home":
            assert "val headingStyle = typo().displaySmall" in source
            assert title.lstrip().startswith("style = headingStyle,")
            assert "maxFontSize = headingStyle.fontSize" in title
            assert "TextAutoSize.StepBased" in title.split("modifier =", 1)[0]
        else:
            assert title.lstrip().startswith("style = typo().displaySmall,")
            header = source.split("// 1. Header", 1)[1].split("var isCommunityPressed", 1)[0]
            assert ".heightIn(min = 56.dp)" in header, "Allow larger font settings"
            assert ".height(56.dp)" not in header, "A fixed header can clip the scaled title"


def check_font_face():
    data = FONT.read_bytes()
    count = struct.unpack_from(">H", data, 4)[0]
    tables = {}
    for index in range(count):
        tag, _, offset, length = struct.unpack_from(">4sIII", data, 12 + 16 * index)
        tables[tag] = data[offset:offset + length]
    assert b"fvar" not in tables and b"gvar" not in tables, "Expected a fully instanced font"
    assert struct.unpack_from(">H", tables[b"OS/2"], 4)[0] == 800, "Expected ExtraBold weight 800"
    assert struct.unpack_from(">i", tables[b"post"], 4)[0] / 65536 == 0, "Expected upright text"
    assert struct.unpack_from(">H", tables[b"OS/2"], 62)[0] & 1 == 0, "Unexpected italic flag"
    names = tables[b"name"]
    _, count, strings = struct.unpack_from(">3H", names)
    values = []
    for index in range(count):
        platform, _, _, name_id, length, offset = struct.unpack_from(">6H", names, 6 + 12 * index)
        if platform in (0, 3) and name_id in (1, 16):
            values.append(names[strings + offset:strings + offset + length].decode("utf-16-be"))
    assert any("Plus Jakarta Sans" in name for name in values), "Expected the Plus Jakarta Sans family"


if __name__ == "__main__":
    for check in (check_heading_style, check_font_face):
        check()
        print(f"PASS: {check.__name__}")
    print("VERDICT: PASS")
