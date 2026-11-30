package com.groupfour.RMS.ui.theme;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AppIconsTest {

    @Test
    void everyBundledIconLoads() {
        for (FlatSVGIcon icon : AppIcons.all()) {
            assertTrue(icon.hasFound(), "Missing SVG: " + icon.getName());
            assertTrue(icon.getIconWidth() > 0, "Invalid SVG: " + icon.getName());
        }
    }
}
