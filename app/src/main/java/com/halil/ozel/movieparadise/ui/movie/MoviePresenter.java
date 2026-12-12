package com.halil.ozel.movieparadise.ui.movie;

import androidx.leanback.widget.Presenter;

import android.view.ViewGroup;

import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.ui.base.CardLongPressListener;

public class MoviePresenter extends Presenter {

    private CardLongPressListener longPressListener;

    public MoviePresenter() {}

    public void setCardLongPressListener(CardLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new MovieCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        ((MovieCardView) viewHolder.view).bind((Movie) item);
        viewHolder.view.setOnLongClickListener(v -> {
            if (longPressListener == null) {
                return false;
            }
            longPressListener.onCardLongPressed(item);
            return true;
        });
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
        ((MovieCardView) viewHolder.view).unbind();
        viewHolder.view.setOnLongClickListener(null);
    }
}
