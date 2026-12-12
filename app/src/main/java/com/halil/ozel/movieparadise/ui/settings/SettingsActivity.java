package com.halil.ozel.movieparadise.ui.settings;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.halil.ozel.movieparadise.BuildConfig;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.api.ApiKeyInterceptor;
import com.halil.ozel.movieparadise.data.library.LibraryStore;
import com.halil.ozel.movieparadise.ui.base.AccentTheme;

/**
 * Remote-friendly settings: TMDB key, accent colour, embed host, clear history and clear My List.
 * No login and no analytics; every value stays on the device.
 */
public class SettingsActivity extends AppCompatActivity {

    private static final int KEY_LENGTH = 32;

    private LibraryStore store;
    private TextView keyStatus;
    private EditText keyInput;
    private TextView serverToggle;
    private final TextView[] swatches = new TextView[AccentTheme.count()];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        store = LibraryStore.get(this);

        keyStatus = findViewById(R.id.settings_key_status);
        keyInput = findViewById(R.id.settings_key_input);
        serverToggle = findViewById(R.id.settings_server_toggle);

        findViewById(R.id.settings_back).setOnClickListener(v -> finish());
        findViewById(R.id.settings_key_save).setOnClickListener(v -> saveKey());
        findViewById(R.id.settings_key_reset).setOnClickListener(v -> resetKey());
        findViewById(R.id.settings_clear_history)
                .setOnClickListener(v -> confirm(R.string.settings_clear_history_confirm,
                        () -> {
                            store.clearHistory();
                            toast(R.string.settings_cleared);
                        }));
        findViewById(R.id.settings_clear_my_list)
                .setOnClickListener(v -> confirm(R.string.settings_clear_my_list_confirm,
                        () -> {
                            store.clearMyList();
                            toast(R.string.settings_cleared);
                        }));
        serverToggle.setOnClickListener(v -> toggleServer());

        setUpSwatches();
        refreshKeyStatus();
        refreshServerLabel();
    }

    private void setUpSwatches() {
        int[] ids = {R.id.settings_accent_0, R.id.settings_accent_1, R.id.settings_accent_2,
                R.id.settings_accent_3, R.id.settings_accent_4};
        int selected = store.getAccentIndex();
        for (int i = 0; i < ids.length; i++) {
            final int index = i;
            TextView swatch = findViewById(ids[i]);
            swatches[i] = swatch;
            swatch.setContentDescription(getString(R.string.settings_accent_swatch, i + 1));
            swatch.setOnClickListener(v -> selectAccent(index));
            swatch.setOnFocusChangeListener((v, hasFocus) -> paintSwatch(index, hasFocus));
            paintSwatch(index, false);
        }
        selectAccent(selected);
    }

    private void selectAccent(int index) {
        store.setAccentIndex(index);
        for (int i = 0; i < swatches.length; i++) {
            paintSwatch(i, swatches[i].hasFocus());
        }
    }

    private void paintSwatch(int index, boolean focused) {
        TextView swatch = swatches[index];
        if (swatch == null) {
            return;
        }
        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.OVAL);
        shape.setColor(AccentTheme.colorAt(index));
        boolean isSelected = store.getAccentIndex() == index;
        int strokeWidth = focused ? 6 : isSelected ? 4 : 0;
        if (strokeWidth > 0) {
            shape.setStroke(dp(strokeWidth), ContextCompat.getColor(this, R.color.text_primary));
        }
        swatch.setBackground(shape);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void refreshKeyStatus() {
        String override = store.getTmdbKeyOverride();
        String builtIn = BuildConfig.TMDB_API_KEY;
        String active = TextUtils.isEmpty(override) ? builtIn : override;
        if (TextUtils.isEmpty(active)) {
            keyStatus.setText(R.string.settings_tmdb_none);
        } else {
            keyStatus.setText(getString(R.string.settings_tmdb_status, mask(active)));
        }
    }

    private String mask(String key) {
        if (key.length() <= 4) {
            return "****";
        }
        return "••••" + key.substring(key.length() - 4);
    }

    private void saveKey() {
        String key = keyInput.getText() == null ? "" : keyInput.getText().toString().trim();
        if (!isPlausibleKey(key)) {
            toast(R.string.settings_key_invalid);
            return;
        }
        store.setTmdbKeyOverride(key);
        ApiKeyInterceptor.setKeyOverride(key);
        keyInput.setText("");
        refreshKeyStatus();
        toast(R.string.settings_key_saved);
    }

    private void resetKey() {
        store.setTmdbKeyOverride("");
        ApiKeyInterceptor.setKeyOverride(null);
        keyInput.setText("");
        refreshKeyStatus();
        toast(R.string.settings_key_cleared);
    }

    private boolean isPlausibleKey(String key) {
        if (key.length() != KEY_LENGTH) {
            return false;
        }
        for (int i = 0; i < key.length(); i++) {
            if (Character.digit(key.charAt(i), 16) < 0) {
                return false;
            }
        }
        return true;
    }

    private void refreshServerLabel() {
        serverToggle.setText(store.isAlternateServerEnabled()
                ? R.string.settings_server_on
                : R.string.settings_server_off);
    }

    private void toggleServer() {
        store.setAlternateServerEnabled(!store.isAlternateServerEnabled());
        refreshServerLabel();
    }

    private void confirm(int messageRes, Runnable onConfirm) {
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setMessage(messageRes)
                .setNegativeButton(R.string.settings_cancel, null)
                .setPositiveButton(R.string.settings_confirm, (dialog, which) -> onConfirm.run())
                .show();
    }

    private void toast(int messageRes) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show();
    }

}
