package com.halil.ozel.movieparadise.ui.main;

import android.view.ViewGroup;

import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.data.library.ContinueItem;
import com.halil.ozel.movieparadise.ui.base.CardLongPressListener;

/** Renders Continue Watching cards. */
public class ContinuePresenter extends Presenter {

    private CardLongPressListener longPressListener;

    public void setCardLongPressListener(CardLongPressListener listener) {
        this.longPressListener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        return new ViewHolder(new ContinueCardView(parent.getContext()));
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        ContinueCardView view = (ContinueCardView) viewHolder.view;
        view.bind((ContinueItem) item);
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
        ((ContinueCardView) viewHolder.view).unbind();
        viewHolder.view.setOnLongClickListener(null);
    }
}
