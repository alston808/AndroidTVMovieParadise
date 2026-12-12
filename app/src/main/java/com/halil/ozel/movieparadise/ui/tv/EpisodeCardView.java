package com.halil.ozel.movieparadise.ui.tv;

import android.content.Context;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.dagger.modules.HttpClientModule;
import com.halil.ozel.movieparadise.data.models.Episode;
import com.halil.ozel.movieparadise.ui.base.BindableCardView;
import com.halil.ozel.movieparadise.ui.base.GlideUtils;

/** Card for one episode: still, number, title and runtime. */
public class EpisodeCardView extends BindableCardView<Episode> {

    private final ImageView stillImageView;
    private final TextView numberView;
    private final TextView titleView;
    private final TextView runtimeView;
    private int seasonNumber = 1;

    public EpisodeCardView(Context context) {
        super(context);
        stillImageView = findViewById(R.id.episode_still_iv);
        numberView = findViewById(R.id.episode_number_tv);
        titleView = findViewById(R.id.episode_title_tv);
        runtimeView = findViewById(R.id.episode_runtime_tv);
    }

    public void setSeasonNumber(int seasonNumber) {
        this.seasonNumber = seasonNumber;
    }

    @Override
    protected void bind(Episode episode) {
        String stillPath = episode.getStillPath();
        if (stillPath == null || stillPath.isEmpty()) {
            Glide.with(getContext()).load(R.drawable.material_bg).into(stillImageView);
        } else {
            Glide.with(getContext())
                    .load(HttpClientModule.STILL_URL + stillPath)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .placeholder(R.drawable.material_bg)
                    .error(R.drawable.material_bg)
                    .into(stillImageView);
        }
        numberView.setText(getContext().getString(R.string.episode_number_chip,
                seasonNumber, episode.getEpisodeNumber()));
        titleView.setText(episode.getName() == null
                ? getContext().getString(R.string.episode_untitled)
                : episode.getName());
        if (episode.getRuntime() > 0) {
            runtimeView.setVisibility(View.VISIBLE);
            runtimeView.setText(getContext().getString(R.string.episode_runtime,
                    episode.getRuntime()));
        } else {
            runtimeView.setVisibility(View.GONE);
        }
    }

    void unbind() {
        GlideUtils.clearImageView(stillImageView);
        titleView.setText(null);
        numberView.setText(null);
        runtimeView.setText(null);
    }

    @Override
    protected int getLayoutResource() {
        return R.layout.card_episode;
    }
}
