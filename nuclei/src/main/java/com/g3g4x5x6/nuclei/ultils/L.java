package com.g3g4x5x6.nuclei.ultils;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

/**
 * Internationalization helper.
 * <p>
 * Bundle base name: {@code locale/resource}. Supported locales ship as
 * {@code resource_zh_CN.properties} and {@code resource_en_US.properties},
 * with {@code resource.properties} as the English fallback.
 * Call {@link #reload()} after changing {@link Locale#setDefault(Locale)}.
 */
public final class L {
    public static Locale locale = Locale.getDefault();
    private static ResourceBundle rb;

    static {
        reload();
    }

    private L() {
    }

    /**
     * Reload the bundle from the current default locale.
     */
    public static synchronized void reload() {
        locale = Locale.getDefault();
        rb = ResourceBundle.getBundle("locale/resource", locale);
    }

    /**
     * Switch default locale and reload messages.
     */
    public static synchronized void setLocale(Locale newLocale) {
        if (newLocale == null) {
            return;
        }
        Locale.setDefault(newLocale);
        reload();
    }

    public static String M(String key) {
        return resolve(key, null, null);
    }

    /**
     * @param textForTip developer hint / fallback when the key is missing
     */
    public static String M(String key, String textForTip) {
        return resolve(key, textForTip, null);
    }

    public static String M(String key, Object[] params) {
        return resolve(key, null, params);
    }

    public static String M(String key, String textForTip, Object[] params) {
        return resolve(key, textForTip, params);
    }

    private static String resolve(String key, String fallback, Object[] params) {
        if (rb == null) {
            reload();
        }
        String pattern;
        try {
            pattern = rb.getString(key);
        } catch (MissingResourceException | NullPointerException ex) {
            pattern = fallback != null && !fallback.isBlank() ? fallback : key;
        }
        if (params == null || params.length == 0) {
            // Skip MessageFormat so apostrophes / braces in UI text stay intact
            return pattern;
        }
        return new MessageFormat(pattern, locale).format(params);
    }
}
