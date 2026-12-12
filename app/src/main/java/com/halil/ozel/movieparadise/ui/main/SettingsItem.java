package com.halil.ozel.movieparadise.ui.main;

/** Marker item of the single card that opens Settings. */
public final class SettingsItem {

    private static final SettingsItem INSTANCE = new SettingsItem();

    private SettingsItem() {
    }

    public static SettingsItem get() {
        return INSTANCE;
    }
}
