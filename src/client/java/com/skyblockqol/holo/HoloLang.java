package com.skyblockqol.holo;

import net.minecraft.client.resources.language.I18n;

/** Tiny i18n helper: keys live in assets/skyblock-qol/lang/*.json. */
public final class HoloLang {
    private HoloLang() {}

    /** Translated string for {@code skyblockqol.<key>}. */
    public static String t(String key) {
        return I18n.get("skyblockqol." + key);
    }

    /** Translated + formatted string (template uses %s / %d). */
    public static String t(String key, Object... args) {
        return String.format(I18n.get("skyblockqol." + key), args);
    }
}
