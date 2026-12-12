package com.halil.ozel.movieparadise.ui.tv;

import androidx.leanback.widget.Presenter;
import android.view.ViewGroup;
import com.halil.ozel.movieparadise.data.models.TvShow;
import com.halil.ozel.movieparadise.ui.base.CardLongPressListener;

/** Presenter used to render TV show cards. */
public class TvShowPresenter extends Presenter {

    private CardLongPressListener longPressListener;

    public void setCardLongPressListener(CardLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new TvShowCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        ((TvShowCardView) viewHolder.view).bind((TvShow) item);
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
        ((TvShowCardView) viewHolder.view).unbind();
        viewHolder.view.setOnLongClickListener(null);
    }
}
