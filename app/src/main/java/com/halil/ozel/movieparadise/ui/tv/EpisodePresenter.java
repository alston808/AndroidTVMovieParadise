package com.halil.ozel.movieparadise.ui.tv;

import android.view.ViewGroup;

import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.data.models.Episode;
import com.halil.ozel.movieparadise.ui.base.CardLongPressListener;

/** Renders episode cards and forwards long presses (used by My List). */
public class EpisodePresenter extends Presenter {

    private int seasonNumber = 1;
    private CardLongPressListener longPressListener;

    public void setSeasonNumber(int seasonNumber) {
        this.seasonNumber = seasonNumber;
    }

    public void setCardLongPressListener(CardLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new EpisodeCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        EpisodeCardView view = (EpisodeCardView) viewHolder.view;
        view.setSeasonNumber(seasonNumber);
        view.bind((Episode) item);
        view.setOnLongClickListener(v -> {
            if (longPressListener == null) {
                return false;
            }
            longPressListener.onCardLongPressed(item);
            return true;
        });
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
        ((EpisodeCardView) viewHolder.view).unbind();
        viewHolder.view.setOnLongClickListener(null);
    }
}
