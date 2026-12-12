package com.halil.ozel.movieparadise.ui.watch;

import android.content.Context;
import android.content.Intent;

import com.halil.ozel.movieparadise.data.library.ContinueItem;
import com.halil.ozel.movieparadise.data.models.Episode;
import com.halil.ozel.movieparadise.data.models.Movie;

/** Creates the intents that open {@link WatchActivity}. */
public final class PlaybackLauncher {

    public static final String EXTRA_MEDIA_TYPE = "extra_media_type";
    public static final String EXTRA_TMDB_ID = "extra_tmdb_id";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_POSTER_PATH = "extra_poster_path";
    public static final String EXTRA_SEASON = "extra_season";
    public static final String EXTRA_EPISODE = "extra_episode";

    public static final int ACTION_PLAY = 0;
    public static final int ACTION_RETRY_DETAILS = 1;

    private PlaybackLauncher() {
    }

    public static Intent forMovie(Context context, Movie movie) {
        return forMovie(context, movie.getId(), movie.getTitle(), movie.getPosterPath());
    }

    public static Intent forMovie(Context context, String tmdbId, String title, String posterPath) {
        Intent intent = new Intent(context, WatchActivity.class);
        intent.putExtra(EXTRA_MEDIA_TYPE, ContinueItem.TYPE_MOVIE);
        intent.putExtra(EXTRA_TMDB_ID, tmdbId);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_POSTER_PATH, posterPath);
        return intent;
    }

    public static Intent forEpisode(Context context, String tmdbId, String title, String posterPath,
                                    int season, Episode episode) {
        return forEpisode(context, tmdbId, title, posterPath, season,
                episode == null ? 1 : episode.getEpisodeNumber());
    }

    public static Intent forEpisode(Context context, String tmdbId, String title, String posterPath,
                                    int season, int episode) {
        Intent intent = new Intent(context, WatchActivity.class);
        intent.putExtra(EXTRA_MEDIA_TYPE, ContinueItem.TYPE_TV);
        intent.putExtra(EXTRA_TMDB_ID, tmdbId);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_POSTER_PATH, posterPath);
        intent.putExtra(EXTRA_SEASON, season);
        intent.putExtra(EXTRA_EPISODE, episode);
        return intent;
    }

    public static Intent resume(Context context, ContinueItem item) {
        if (item == null) {
            return null;
        }
        if (item.isTv()) {
            return forEpisode(context, item.tmdbId, item.title, item.posterPath, item.season,
                    item.episode);
        }
        return forMovie(context, item.tmdbId, item.title, item.posterPath);
    }
}
