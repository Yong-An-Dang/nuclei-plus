package com.g3g4x5x6.nuclei.ultils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NucleiVersionUtilTest {
    @Test
    void parsesSemver() {
        int[] v = NucleiVersionUtil.parse("v3.11.1");
        assertArrayEquals(new int[]{3, 11, 1}, v);
    }

    @Test
    void comparesVersions() {
        assertTrue(NucleiVersionUtil.isAtLeast("3.11.1", "3.0.0"));
        assertTrue(NucleiVersionUtil.isAtLeast("3.11.1", "3.11.1"));
        assertFalse(NucleiVersionUtil.isAtLeast("2.9.0", "3.0.0"));
    }

    @Test
    void targetVersionConstant() {
        assertEquals("3.11.1", NucleiVersionUtil.TARGET_VERSION);
    }
}
