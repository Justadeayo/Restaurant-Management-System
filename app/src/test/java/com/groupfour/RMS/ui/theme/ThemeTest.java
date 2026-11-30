package com.groupfour.RMS.ui.theme;

import org.junit.jupiter.api.Test;

import javax.swing.JMenuBar;
import javax.swing.UIManager;
import java.awt.Color;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ThemeTest {

    @Test
    void menuBarUsesBlackTextOnLightBackground() {
        Theme.install();

        assertEquals(Color.BLACK, UIManager.getColor("MenuBar.foreground"));
        assertEquals(Theme.SURFACE, UIManager.getColor("MenuBar.background"));
        assertEquals(Color.BLACK, new JMenuBar().getForeground());
    }
}
