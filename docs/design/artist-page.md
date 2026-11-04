# Artist detail page

Approved direction: immersive artist artwork, recognizable logos, Google Sans Flex
display typography, prominent Shuffle and labeled Follow actions, and clearer music
sections. Scope is the artist destination only; player, dock, routes, and repositories
are unchanged.

## Direction contract

- **Thesis:** artist identity leads, but starting music and following the artist remain
  obvious without interpreting an icon-only control strip.
- **Own-world:** retain the artwork-derived dark surface and real artist imagery;
  Google Sans Flex at weight 900 / slant -10 for fallback hero names only. Standard
  typography and native Material controls carry ordinary content.
- **Story:** recognize the artist, shuffle or follow, then explore popular tracks,
  liked songs, releases, videos, related artists, and the description.
- **First viewport:** full-width artwork/video, protected back/share/video controls,
  left-aligned identity, then a filled Shuffle and outlined Follow pair. Radio and
  platform-gated Cast are secondary. Primary actions stack on narrow screens or at
  larger text sizes; title height may grow without covering navigation controls.
- **Form:** existing native artist destination; surface-specific layout, no global
  visual-system replacement. Album covers become 200dp; shared section headings
  align with 24dp gutters. Scrolling reveals a compact artist toolbar.
- **Finish:** verify syntax, retained action wiring, and layout structure without
  local builds. Compilation, device screenshots, text-scale behavior, and gesture
  testing remain unverified until a remote APK is installed.

## Preservation checklist

Keep canvas/picture toggling, artist logos, sharing, Shuffle, Radio, Follow, native
Cast routing, liked-song navigation, track playback/queue actions, multi-selection,
playlist sheets, release navigation, description links, and system back handling.

## Implemented safeguards and verification

- **Identity contrast:** title and metadata sit over a 72%-black floor that grows
  with the identity. Fixed 24dp fades occupy its top/bottom padding, protecting
  additional title lines while blending back into the page background.
- **Shuffle contrast:** the artist-accent container is opaque. Its foreground is
  black when luminance exceeds 0.179, otherwise white. The label explicitly uses
  that color rather than the force-dark typography's white; the icon inherits it.
- **Primary-action reflow:** Shuffle and Follow stack below 360dp or at font scale
  1.3 and above; otherwise the flow allows two actions per row.

Static Kotlin parsing, layout-structure checks, and modeled contrast checks pass.
All 53 existing playback, navigation, sharing, and selection calls retain their
arguments. The independent reviewer scored both contrast corrections resolved
at static scope only. These checks do not prove compilation or runtime behavior.
Native captures, text-scale execution, gestures, and Cast interaction remain
unverified; no local build or CI monitoring was performed.
