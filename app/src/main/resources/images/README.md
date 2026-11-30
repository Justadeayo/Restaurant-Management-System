# Bundled images

Put the application logo in this folder. The first file found from this list is
used on the login screen and as the window icon:

1. `logo.png`  ← recommended
2. `logo.jpg`
3. `logo.jpeg`
4. `logo.gif`
5. `logo.bmp`
6. `logo.webp`

A transparent PNG with a square shape (for example 256 × 256 px) works best.
`ImageResources` scales it down with Thumbnailator, keeps the aspect ratio and
does not enlarge small images.

PNG, JPEG and GIF work with no extra setup. To read ICO, WebP, TIFF, PSD or
BMP, add the matching TwelveMonkeys ImageIO module to `app/build.gradle`, e.g.:

```gradle
implementation 'com.twelvemonkeys.imageio:imageio-webp:3.12.0'
```

If no logo is present, the login screen keeps the fork-and-knife symbol, so the
application still runs before the image is added.

Other images can be loaded from the same classpath with:

```java
ImageIcon icon = ImageResources.icon("/images/dish.png", 64, 64);
```

Paths must start with `/` and are relative to `src/main/resources`.
