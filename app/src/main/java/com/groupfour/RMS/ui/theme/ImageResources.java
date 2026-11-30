package com.groupfour.RMS.ui.theme;

import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads images bundled in {@code resources/images} and scales them for Swing.
 *
 * <p>Uses Thumbnailator so logos keep their aspect ratio and stay sharp when
 * resized. PNG, JPEG and GIF work out of the box through ImageIO. If you save
 * a logo in another format (ICO, WebP, TIFF), add the matching TwelveMonkeys
 * ImageIO module to {@code app/build.gradle}.</p>
 *
 * <p>Missing or unreadable files are reported as {@code Optional.empty()}
 * instead of throwing, so the application still starts before the logo has
 * been added.</p>
 */
public final class ImageResources {

    private static final Logger LOG = Logger.getLogger(ImageResources.class.getName());

    /** First existing file in this list is used as the application logo. */
    private static final List<String> LOGO_CANDIDATES = List.of(
            "/images/logo.png",
            "/images/logo.jpg",
            "/images/logo.jpeg",
            "/images/logo.gif",
            "/images/logo.bmp",
            "/images/logo.webp",
            "/logo.png",
            "/logo.jpg",
            "/logo.jpeg",
            "/logo.gif");

    private ImageResources() {
    }

    /** Reads an image as-is from the classpath. */
    public static Optional<BufferedImage> load(String resourcePath) {
        InputStream in = open(resourcePath);
        if (in == null) {
            return Optional.empty();
        }
        try (in) {
            return Optional.ofNullable(ImageIO.read(in));
        } catch (IOException ex) {
            LOG.log(Level.WARNING, "Could not read image: " + resourcePath, ex);
            return Optional.empty();
        }
    }

    /**
     * Loads and scales an image to fit inside {@code width x height} without
     * changing its aspect ratio or enlarging a smaller source image.
     */
    public static Optional<BufferedImage> scaled(String resourcePath, int width, int height) {
        InputStream in = open(resourcePath);
        if (in == null) {
            return Optional.empty();
        }
        try (in) {
            BufferedImage image = Thumbnails.of(in)
                    .size(width, height)
                    .asBufferedImage();
            return Optional.of(image);
        } catch (IOException | RuntimeException ex) {
            LOG.log(Level.WARNING, "Could not scale image: " + resourcePath, ex);
            return Optional.empty();
        }
    }

    /** Convenience wrapper for components that need an {@link ImageIcon}. */
    public static ImageIcon icon(String resourcePath, int width, int height) {
        return scaled(resourcePath, width, height)
                .map(ImageIcon::new)
                .orElse(null);
    }

    /** The bundled logo, scaled to {@code size x size}, or {@code null} if absent. */
    public static ImageIcon logo(int size) {
        for (String path : LOGO_CANDIDATES) {
            ImageIcon icon = icon(path, size, size);
            if (icon != null) {
                return icon;
            }
        }
        return null;
    }

    /** A set of logo sizes for {@link javax.swing.JFrame#setIconImages(List)}. */
    public static List<Image> windowIcons() {
        List<Image> icons = new ArrayList<>();
        for (String path : LOGO_CANDIDATES) {
            Optional<BufferedImage> source = load(path);
            if (source.isEmpty()) {
                continue;
            }
            BufferedImage original = source.get();
            for (int size : new int[]{16, 24, 32, 48, 64}) {
                if (original.getWidth() >= size || size == 16) {
                    Optional<BufferedImage> scaled = scaled(path, size, size);
                    scaled.ifPresent(icons::add);
                }
            }
            if (!icons.isEmpty()) {
                return icons;
            }
        }
        return icons;
    }

    /** Path of the first logo found, for diagnostics; empty when none is bundled. */
    public static Optional<String> logoPath() {
        for (String path : LOGO_CANDIDATES) {
            if (ImageResources.class.getResource(path) != null) {
                return Optional.of(path);
            }
        }
        return Optional.empty();
    }

    private static InputStream open(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        String path = resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath;
        return ImageResources.class.getResourceAsStream(path);
    }
}
