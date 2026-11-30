/*
 * Restaurant Management System Tests
 */
package com.groupfour.RMS.ui.theme;

import org.junit.jupiter.api.Test;

import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UiResourcesTest {

    @Test
    void fontsCanBeInstalledWithOrWithoutBundledTtfFiles() {
        assertDoesNotThrow(AppFonts::install);
        assertNotNull(AppFonts.font(Font.PLAIN, 12));
        assertNotNull(AppFonts.font(Font.BOLD, 18));
        assertNotNull(Theme.font(Font.BOLD, 14));
    }

    @Test
    void bundledFiraMonoFontIsRegistered() {
        AppFonts.install();
        assertTrue(AppFonts.usingBundledFont());
        assertTrue(AppFonts.font(Font.PLAIN, 12).getFamily().startsWith("FiraMono"));
    }

    @Test
    void missingImageReturnsEmptyInsteadOfThrowing() {
        assertTrue(ImageResources.load("/images/no-such-logo.png").isEmpty());
        assertNull(ImageResources.icon("/images/no-such-logo.png", 32, 32));
    }
}
