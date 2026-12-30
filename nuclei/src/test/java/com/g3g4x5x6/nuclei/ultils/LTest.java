package com.g3g4x5x6.nuclei.ultils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class LTest {
    private final Locale original = Locale.getDefault();

    @AfterEach
    void restore() {
        Locale.setDefault(original);
        L.reload();
    }

    @Test
    void resolvesChineseBundle() {
        L.setLocale(Locale.SIMPLIFIED_CHINESE);
        String tip = L.M("dialog.title.tip");
        assertEquals("提示", tip);
    }

    @Test
    void resolvesEnglishBundle() {
        L.setLocale(Locale.US);
        String tip = L.M("dialog.title.tip");
        assertEquals("Notice", tip);
    }

    @Test
    void fallsBackToDeveloperTipWhenKeyMissing() {
        L.setLocale(Locale.US);
        String value = L.M("this.key.does.not.exist", "fallback-text");
        assertEquals("fallback-text", value);
    }

    @Test
    void formatsParameters() {
        L.setLocale(Locale.US);
        String value = L.M("nuclei.version.ok", new Object[]{"3.11.1", "3.11.1"});
        assertTrue(value.contains("3.11.1"));
    }
}
