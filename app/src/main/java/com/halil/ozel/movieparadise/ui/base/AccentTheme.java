package com.halil.ozel.movieparadise.ui.base;

import android.content.Context;

import androidx.annotation.ColorInt;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.library.LibraryStore;

/**
 * The single accent colour of the app. The accent is used only for focus and for Play.
 */
public final class AccentTheme {

    private static final int[] COLORS = {
            0xFFE50914, // CineSrc red
            0xFFF5A524, // amber
            0xFF00E0A4, // teal
            0xFF4C8DFF, // blue
            0xFFE24AB4  // magenta
    };

    private AccentTheme() {
    }

    public static int count() {
        return COLORS.length;
    }

    @ColorInt
    public static int colorAt(int index) {
        if (index < 0 || index >= COLORS.length) {
            return COLORS[0];
        }
        return COLORS[index];
    }

    @ColorInt
    public static int current(Context context) {
        return colorAt(LibraryStore.get(context).getAccentIndex());
    }

    @ColorInt
    public static int defaultColor(Context context) {
        return context.getColor(R.color.accent_color);
    }
}
