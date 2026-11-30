package com.groupfour.RMS.ui.theme;

import org.junit.jupiter.api.Test;

import javax.swing.JTable;
import java.awt.Font;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class AppFontsTest {

    private static final String NAIRA_SAMPLE = "Total: ₦1,200.00";

    @Test
    void plainTextKeepsTheNormalFont() {
        Font chosen = Theme.fontFor("Plain ASCII 123", Font.PLAIN, 14);

        assertEquals(Theme.font(Font.PLAIN, 14).getFamily(), chosen.getFamily());
        assertTrue(AppFonts.canDisplay(chosen, "Plain ASCII 123"));
    }

    @Test
    void missingGlyphIsDetected() {
        assumeTrue(AppFonts.usingBundledFont(), "Bundled font is not installed here");

        assertFalse(AppFonts.canDisplay(Theme.font(Font.PLAIN, 14), NAIRA_SAMPLE));
    }

    @Test
    void nairaTextGetsAFontThatCanRenderIt() {
        Font chosen = Theme.fontFor(NAIRA_SAMPLE, Font.BOLD, 17);

        assertTrue(AppFonts.canDisplay(chosen, NAIRA_SAMPLE), "Chosen font still renders ? for the Naira sign");
        assertEquals(Font.BOLD, chosen.getStyle());
        assertEquals(17, chosen.getSize());
    }

    @Test
    void styledTableAndHeaderUseCoveredFonts() {
        String header = "Total (₦)";
        JTable table = new JTable(new Object[][]{}, new Object[]{header});

        Theme.styleTable(table, header);

        assertTrue(AppFonts.canDisplay(table.getFont(), header));
        assertTrue(AppFonts.canDisplay(table.getTableHeader().getFont(), header));
    }
}
