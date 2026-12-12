package com.halil.ozel.movieparadise.ui.main;

import android.view.ViewGroup;

import androidx.leanback.widget.Presenter;

/** Presenter for the single Settings card. */
public class SettingsCardPresenter extends Presenter {

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new SettingsCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        ((SettingsCardView) viewHolder.view).bind(item);
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
        viewHolder.view.setOnLongClickListener(null);
    }
}
