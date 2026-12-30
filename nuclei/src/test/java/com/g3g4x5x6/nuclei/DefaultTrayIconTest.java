package com.g3g4x5x6.nuclei;

import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultTrayIconTest {

    private static final Rectangle SCREEN = new Rectangle(0, 0, 1920, 1080);
    private static final Dimension MENU = new Dimension(180, 120);

    @Test
    void bottomRightTrayOpensMenuAboveAndLeftOfPointer() {
        Point location = DefaultTrayIcon.menuLocation(new Point(1880, 1060), MENU, SCREEN);
        assertEquals(1700, location.x);
        assertEquals(940, location.y);
        assertTrue(location.x + MENU.width <= SCREEN.x + SCREEN.width);
        assertTrue(location.y + MENU.height <= SCREEN.y + SCREEN.height);
    }

    @Test
    void topTrayOpensMenuBelowPointer() {
        Point location = DefaultTrayIcon.menuLocation(new Point(1600, 20), MENU, SCREEN);
        assertEquals(1600, location.x);
        assertEquals(20, location.y);
    }

    @Test
    void iconRelativeCornerIsNotUsedWhenPointerIsElsewhere() {
        // A tray event whose component coordinates are near 0,0 must not be
        // treated as the menu position when the pointer is at the tray.
        Point pointer = new Point(1850, 1040);
        Point location = DefaultTrayIcon.menuLocation(pointer, MENU, SCREEN);
        assertTrue(location.x > 1000);
        assertTrue(location.y > 800);
    }
}
