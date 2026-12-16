# A-Music launcher icon

The adaptive icon vector drawables are the source of truth:

| File | Purpose |
|------|---------|
| `res/drawable/ic_launcher_background.xml` | Adaptive background (fuchsia → indigo gradient) |
| `res/drawable/ic_launcher_foreground.xml` | Adaptive foreground (beamed note, rings, sparkles) |
| `ic_launcher.svg` | Generated combined preview (visible 72dp area, rounded) |

Regenerate the SVG, the legacy `mipmap-*/ic_launcher.png` files (API < 26) and the fastlane store icon after editing the drawables:

```bash
python tools/render_launcher_icon.py
```

Requires Pillow and Google Chrome or Microsoft Edge (used headless to rasterise the SVG).
