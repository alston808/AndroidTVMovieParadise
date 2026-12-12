package com.halil.ozel.movieparadise.ui.main;

import android.content.Context;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.ui.base.BindableCardView;

/** Single card that opens the Settings screen from the last home row. */
public class SettingsCardView extends BindableCardView<Object> {

    public SettingsCardView(Context context) {
        super(context);
        setContentDescription(context.getString(R.string.settings));
    }

    @Override
    protected void bind(Object data) {
        // Static card: the layout carries the icon and label.
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.card_settings;
    }
}
