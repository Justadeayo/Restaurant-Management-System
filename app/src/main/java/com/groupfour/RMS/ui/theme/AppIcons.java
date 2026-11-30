package com.groupfour.RMS.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;

import java.awt.Color;
import java.util.List;

/**
 * SVG icons used throughout the application.
 *
 * <p>These are real vector images loaded with FlatLaf's {@link FlatSVGIcon},
 * not Unicode glyphs typed into labels, so they never render as question marks
 * or tofu boxes on a machine that lacks a particular font. The files live in
 * {@code resources/icons} and are recoloured to match the RMS palette.</p>
 */
public final class AppIcons {

    /** Muted tone used for text on the dark green app bar. */
    private static final Color MUTED_ON_DARK = new Color(0xC9D6D1);

    public static final FlatSVGIcon CHECK          = themed("check", 16, Theme.SUCCESS);
    public static final FlatSVGIcon CHECK_SMALL    = themed("check", 14, Theme.SUCCESS);
    public static final FlatSVGIcon CLOCK          = themed("clock", 16, Theme.WARNING);
    public static final FlatSVGIcon CIRCLE_DOT     = themed("circle-dot", 14, Theme.WARNING);
    public static final FlatSVGIcon CIRCLE         = themed("circle", 14, Theme.TEXT_MUTED);
    public static final FlatSVGIcon UTENSILS       = themed("utensils", 16, MUTED_ON_DARK);
    public static final FlatSVGIcon UTENSILS_LOGIN = themed("utensils", 64, Theme.ACCENT);
    public static final FlatSVGIcon LOGOUT         = themed("log-out", 16, Theme.DANGER);
    public static final FlatSVGIcon INFO           = themed("info", 16, Theme.TEXT);
    public static final FlatSVGIcon CHEVRON_DOWN   = themed("chevron-down", 14, Theme.TEXT);

    private AppIcons() {
    }

    /** Loads an SVG from the classpath at the requested size. */
    public static FlatSVGIcon svg(String name, int size) {
        return new FlatSVGIcon("icons/" + name + ".svg", size, size);
    }

    /** Loads an SVG and paints it in a single colour. */
    public static FlatSVGIcon themed(String name, int size, Color color) {
        FlatSVGIcon icon = svg(name, size);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(original -> color));
        return icon;
    }

    /** All bundled icons, useful for resource checks. */
    public static List<FlatSVGIcon> all() {
        return List.of(CHECK, CHECK_SMALL, CLOCK, CIRCLE_DOT, CIRCLE,
                UTENSILS, UTENSILS_LOGIN, LOGOUT, INFO, CHEVRON_DOWN);
    }
}
