package com.halil.ozel.movieparadise.ui.tv;

import android.graphics.Color;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.leanback.widget.Presenter;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.models.Season;
import com.halil.ozel.movieparadise.ui.base.TvFocusHelper;

/** Focusable "Season N" chips on the TV detail screen. */
public class SeasonChipPresenter extends Presenter {

    public interface OnSeasonClickedListener {
        void onSeasonClicked(Season season);
    }

    @Nullable
    private final OnSeasonClickedListener listener;
    private int selectedSeason = -1;

    public SeasonChipPresenter(@Nullable OnSeasonClickedListener listener) {
        this.listener = listener;
    }

    public void setSelectedSeason(int selectedSeason) {
        this.selectedSeason = selectedSeason;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent) {
        TextView chip = new TextView(parent.getContext());
        int paddingH = parent.getResources().getDimensionPixelSize(R.dimen.full_padding);
        int paddingV = parent.getResources().getDimensionPixelSize(R.dimen.chip_vertical_padding);
        chip.setPadding(paddingH, paddingV, paddingH, paddingV);
        chip.setTextColor(Color.WHITE);
        chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        chip.setMinHeight(parent.getResources().getDimensionPixelSize(R.dimen.min_touch_target));
        chip.setGravity(android.view.Gravity.CENTER);
        chip.setLayoutParams(new ViewGroup.MarginLayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        TvFocusHelper.applyChip(chip);
        return new ViewHolder(chip);
    }

    @Override
    public void onBindViewHolder(ViewHolder viewHolder, Object item) {
        Season season = (Season) item;
        TextView chip = (TextView) viewHolder.view;
        chip.setText(chip.getContext().getString(R.string.season_chip, season.getSeasonNumber()));
        chip.setBackgroundResource(season.getSeasonNumber() == selectedSeason
                ? R.drawable.tv_focus_chip_selected
                : R.drawable.tv_focus_chip);
        if (listener != null) {
            chip.setOnClickListener(v -> listener.onSeasonClicked(season));
        } else {
            chip.setOnClickListener(null);
        }
    }

    @Override
    public void onUnbindViewHolder(ViewHolder viewHolder) {
        viewHolder.view.setOnClickListener(null);
    }
}
