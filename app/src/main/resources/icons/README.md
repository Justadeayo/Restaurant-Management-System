# Bundled SVG icons

The icons in this folder are from [Lucide](https://lucide.dev/), used as real
SVG images through FlatLaf's `FlatSVGIcon`. They are not font glyphs, so they
render the same on every machine instead of occasionally showing as `?`.

Files currently bundled:

| File | Used for |
|---|---|
| `check.svg` | completed order, active screen |
| `clock.svg` | pending order |
| `circle-dot.svg` | current step in an order tracker |
| `circle.svg` | future step in an order tracker |
| `utensils.svg` | restaurant branding / login fallback |
| `log-out.svg` | logout actions |
| `info.svg` | About RMS |
| `chevron-down.svg` | Menu dropdown |

`AppIcons` recolours them to the RMS palette and exposes named constants. To
add another icon, download its SVG from Lucide into this folder and add a
constant to `AppIcons` — no font installation is needed.

## Licence

Lucide icons are distributed under the ISC licence; several (including `check`
and `info`) are derived from Feather and carry the MIT licence. The full
upstream licence text is kept in `LICENSE.txt` in this folder.
