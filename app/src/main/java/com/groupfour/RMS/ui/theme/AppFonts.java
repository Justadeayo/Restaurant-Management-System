package com.groupfour.RMS.ui.theme;

import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Registers the Fira Mono Nerd Font files bundled in {@code resources/fonts}
 * so the whole application can use them without installing anything on Windows.
 *
 * <p>Any {@code .ttf} or {@code .otf} placed in that folder is picked up
 * automatically. The "FiraMono Nerd Font" family is preferred for the
 * interface, with the Mono and Propo variants used if that one is absent. If
 * no font file is found the application quietly falls back to a system font,
 * so the app still starts while the fonts are being added.</p>
 *
 * <p>Call {@link #install()} before FlatLaf is set up and before any component
 * is created. See {@code App.main()}.</p>
 */
public final class AppFonts {

    private static final Logger LOG = Logger.getLogger(AppFonts.class.getName());
    private static final String RESOURCE_DIR = "/fonts/";

    /** Filenames used by Fira Mono Nerd Font releases (others are discovered too). */
    private static final List<String> KNOWN_FILES = List.of(
            "FiraMonoNerdFont-Regular.otf",
            "FiraMonoNerdFont-Medium.otf",
            "FiraMonoNerdFont-Bold.otf",
            "FiraMonoNerdFontMono-Regular.otf",
            "FiraMonoNerdFontMono-Medium.otf",
            "FiraMonoNerdFontMono-Bold.otf",
            "FiraMonoNerdFontPropo-Regular.otf",
            "FiraMonoNerdFontPropo-Medium.otf",
            "FiraMonoNerdFontPropo-Bold.otf",
            "Fira Mono Nerd Font Regular.otf",
            "FiraMonoNerdFont-Regular.ttf");

    private static final List<String> PREFERRED_FAMILIES = List.of(
            "FiraMono Nerd Font", "FiraMonoNerdFont",
            "FiraMono Nerd Font Mono", "FiraMonoNerdFontMono",
            "FiraMono Nerd Font Propo", "FiraMonoNerdFontPropo");

    /** Families tried, in order, when the preferred font lacks a character. */
    private static final List<String> COVERAGE_FALLBACKS = List.of(
            "Segoe UI", "Arial", "Tahoma", "Noto Sans", "DejaVu Sans",
            Font.DIALOG, Font.SANS_SERIF);

    private static boolean installed;
    private static String family;
    private static String fallbackFamily = Font.SANS_SERIF;
    private static final Map<Integer, Font> BASE_FONTS = new LinkedHashMap<>();

    private AppFonts() {
    }

    /** Registers every bundled font file. Safe to call more than once. */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;

        GraphicsEnvironment environment = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Map<String, Map<Integer, Font>> byFamily = new LinkedHashMap<>();
        for (FontSource source : fontSources()) {
            try (InputStream in = source.open()) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, in);
                environment.registerFont(font);
                // Font.createFont always reports style PLAIN, so the weight has
                // to come from the filename (Regular / Medium / Bold).
                int style = styleFromName(source.name());
                Font styled = style == Font.PLAIN ? font : font.deriveFont(style, 12f);
                byFamily.computeIfAbsent(font.getFamily(), key -> new LinkedHashMap<>())
                        .putIfAbsent(style, styled);
            } catch (IOException | FontFormatException | RuntimeException ex) {
                LOG.log(Level.WARNING, "Could not load font: " + source.name(), ex);
            }
        }

        if (!byFamily.isEmpty()) {
            for (String preferred : PREFERRED_FAMILIES) {
                for (String name : byFamily.keySet()) {
                    if (name.equalsIgnoreCase(preferred)) {
                        family = name;
                        break;
                    }
                }
                if (family != null) {
                    break;
                }
            }
            if (family == null) {
                family = byFamily.keySet().iterator().next();
            }
            // Only use weights from the chosen family, never another variant.
            BASE_FONTS.putAll(byFamily.get(family));
            LOG.info("Using bundled font: " + family + " (" + BASE_FONTS.size() + " weight(s))");
        }
    }

    /** The registered family name, or the first usable system fallback. */
    public static String family(String... fallbacks) {
        install();
        if (family != null) {
            return family;
        }

        Set<String> available = new LinkedHashSet<>(
                List.of(GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getAvailableFontFamilyNames()));
        for (String candidate : fallbacks) {
            for (String name : available) {
                if (name.equalsIgnoreCase(candidate)) {
                    fallbackFamily = name;
                    return name;
                }
            }
        }
        fallbackFamily = Font.SANS_SERIF;
        return fallbackFamily;
    }

    /** A font in the bundled family, with the exact style and size requested. */
    public static Font font(int style, int size) {
        install();
        Font base = BASE_FONTS.get(style);
        if (base == null) {
            base = BASE_FONTS.get(Font.PLAIN);
        }
        if (base != null) {
            // The base already carries the requested weight, so only resize it.
            return base.deriveFont((float) size);
        }
        return new Font(fallbackFamily, style, size);
    }

    /**
     * Checks whether a font can actually draw every visible character in a
     * string. Missing glyphs are what Swing paints as {@code ?} or a tofu box.
     * Whitespace and control characters are ignored.
     */
    public static boolean canDisplay(Font font, String text) {
        if (font == null || text == null || text.isEmpty()) {
            return true;
        }
        return text.codePoints()
                .filter(cp -> !Character.isWhitespace(cp) && !Character.isISOControl(cp))
                .allMatch(font::canDisplay);
    }

    /**
     * Returns the normal UI font when it can render {@code sample}; otherwise
     * the first available font that can. This keeps the bundled typeface for
     * ordinary text while covering characters it does not contain (for
     * example the Naira sign, U+20A6).
     */
    public static Font fontFor(String sample, int style, int size) {
        Font preferred = font(style, size);
        if (canDisplay(preferred, sample)) {
            return preferred;
        }

        for (String name : COVERAGE_FALLBACKS) {
            Font candidate = new Font(name, style, size);
            if (canDisplay(candidate, sample)) {
                LOG.fine(() -> "Font " + preferred.getFamily() + " cannot render "
                        + preview(sample) + "; using " + candidate.getFamily());
                return candidate;
            }
        }

        LOG.warning("No available font can render " + preview(sample));
        return new Font(Font.DIALOG, style, size);
    }

    private static String preview(String text) {
        String quoted = "\"" + text + "\"";
        return quoted.length() <= 40 ? quoted : quoted.substring(0, 37) + "...\"";
    }

    /** True when at least one bundled font file was registered. */
    public static boolean usingBundledFont() {
        install();
        return family != null;
    }

    // ---- Discovery -------------------------------------------------------

    private interface Opener {
        InputStream open() throws IOException;
    }

    private record FontSource(String name, Opener opener) {
        InputStream open() throws IOException {
            return opener.open();
        }
    }

    private static List<FontSource> fontSources() {
        Map<String, FontSource> found = new LinkedHashMap<>();

        // Known names on the classpath, including inside a packaged jar.
        for (String name : KNOWN_FILES) {
            if (AppFonts.class.getResource(RESOURCE_DIR + name) != null) {
                String resource = name;
                found.put(name, new FontSource(name, () -> openResource(resource)));
            }
        }

        // Any other font file beside them when resources are a plain folder (Gradle run).
        URL dir = AppFonts.class.getResource(RESOURCE_DIR);
        if (dir != null && "file".equalsIgnoreCase(dir.getProtocol())) {
            try {
                addFolder(found, Path.of(dir.toURI()), false);
            } catch (Exception ex) {
                LOG.log(Level.FINE, "Could not scan font resources", ex);
            }
        }

        // Also accept a top-level resources/ folder if that is where they were saved.
        for (Path candidate : nearbyFolders()) {
            addFolder(found, candidate, true);
        }

        return new ArrayList<>(found.values());
    }

    private static InputStream openResource(String name) throws IOException {
        InputStream in = AppFonts.class.getResourceAsStream(RESOURCE_DIR + name);
        if (in == null) {
            throw new IOException("Font not found on classpath: " + name);
        }
        return in;
    }

    private static void addFolder(Map<String, FontSource> found, Path folder, boolean recursive) {
        if (!Files.isDirectory(folder)) {
            return;
        }
        try (Stream<Path> files = Files.list(folder)) {
            files.filter(Files::isRegularFile)
                    .filter(p -> isFontFile(p.getFileName().toString()))
                    .forEach(path -> {
                        String name = path.getFileName().toString();
                        found.putIfAbsent(name, new FontSource(name, () -> Files.newInputStream(path)));
                    });
        } catch (IOException ex) {
            LOG.log(Level.FINE, "Could not list font folder " + folder, ex);
        }
        if (recursive) {
            try (Stream<Path> children = Files.list(folder)) {
                children.filter(Files::isDirectory)
                        .forEach(child -> addFolder(found, child, false));
            } catch (IOException ex) {
                LOG.log(Level.FINE, "Could not list subfolders of " + folder, ex);
            }
        }
    }

    private static boolean isFontFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".ttf") || lower.endsWith(".otf");
    }

    private static int styleFromName(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        boolean bold = lower.contains("bold") || lower.contains("semibold");
        boolean italic = lower.contains("italic") || lower.contains("oblique");
        if (bold && italic) {
            return Font.BOLD | Font.ITALIC;
        }
        if (bold) {
            return Font.BOLD;
        }
        return italic ? Font.ITALIC : Font.PLAIN;
    }

    private static List<Path> nearbyFolders() {
        List<Path> folders = new ArrayList<>();
        Path current = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath();
        for (int i = 0; i < 5 && current != null; i++, current = current.getParent()) {
            addIfPresent(folders, current.resolve("resources/fonts"));
            addIfPresent(folders, current.resolve("resources"));
            addIfPresent(folders, current.resolve("app/src/main/resources/fonts"));
        }
        return folders;
    }

    private static void addIfPresent(List<Path> folders, Path path) {
        if (Files.isDirectory(path) && !folders.contains(path)) {
            folders.add(path);
        }
    }
}
