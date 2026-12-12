package com.halil.ozel.movieparadise.ui.main;

import android.view.ViewGroup;

import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.CardLongPressListener;
import com.halil.ozel.movieparadise.ui.movie.MovieCardView;

/** Renders both movie and TV cards for the mixed My List row. */
public class MyListPresenter extends Presenter {

    private CardLongPressListener longPressListener;

    public void setCardLongPressListener(CardLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new MovieCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        MovieCardView view = (MovieCardView) viewHolder.view;
        if (item instanceof Movie) {
            view.showPosterAndTitle(((Movie) item).getPosterPath(), ((Movie) item).getTitle());
        } else if (item instanceof TvShow) {
            view.showPosterAndTitle(((TvShow) item).getPosterPath(), ((TvShow) item).getName());
        }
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
        viewHolder.view.setOnLongClickListener(null);
    }
}
