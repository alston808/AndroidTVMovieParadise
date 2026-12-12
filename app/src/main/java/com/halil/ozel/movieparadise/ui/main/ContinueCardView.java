package com.halil.ozel.movieparadise.ui.main;

import android.content.Context;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.dagger.modules.HttpClientModule;
import com.halil.ozel.movieparadise.data.library.ContinueItem;
import com.halil.ozel.movieparadise.ui.base.BindableCardView;
import com.halil.ozel.movieparadise.ui.base.GlideUtils;

/** Poster card with the watched progress of one Continue Watching entry. */
public class ContinueCardView extends BindableCardView<ContinueItem> {

    private final ImageView posterView;
    private final TextView titleView;
    private final TextView subtitleView;
    private final ProgressBar progressBar;

    public ContinueCardView(Context context) {
        super(context);
        posterView = findViewById(R.id.poster_iv);
        titleView = findViewById(R.id.title_tv);
        subtitleView = findViewById(R.id.subtitle_tv);
        progressBar = findViewById(R.id.resume_progress);
    }

    @Override
    protected void bind(ContinueItem item) {
        if (item.posterPath == null || item.posterPath.isEmpty()) {
            Glide.with(getContext()).load(R.drawable.popcorn).into(posterView);
        } else {
            Glide.with(getContext())
                    .load(HttpClientModule.POSTER_URL + item.posterPath)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.popcorn)
                    .error(R.drawable.popcorn)
                    .into(posterView);
        }
        titleView.setText(item.title);
        subtitleView.setText(buildSubtitle(item));
        progressBar.setProgress(item.progressPercent());
        setContentDescription(item.title);
    }

    private String buildSubtitle(ContinueItem item) {
        if (item.isTv()) {
            long minutesLeft = item.durationMs > 0L
                    ? Math.max(1L, (item.durationMs - item.positionMs) / 60_000L) : 0L;
            String episodeLabel = getContext().getString(R.string.episode_number_chip,
                    item.season, item.episode);
            return minutesLeft > 0L
                    ? getContext().getString(R.string.continue_subtitle_time,
                    episodeLabel, minutesLeft)
                    : episodeLabel;
        }
        return getContext().getString(R.string.continue_percent, item.progressPercent());
    }

    void unbind() {
        GlideUtils.clearImageView(posterView);
        titleView.setText(null);
        subtitleView.setText(null);
        progressBar.setProgress(0);
        setContentDescription(null);
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.card_continue;
    }
}
