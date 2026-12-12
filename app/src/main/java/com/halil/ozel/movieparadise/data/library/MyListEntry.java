package com.halil.ozel.movieparadise.data.library;

import com.halil.ozel.movieparadise.data.models.Movie;
import com.halil.ozel.movieparadise.data.models.TvShow;

/**
 * One saved title of "My List". Keeps the whole card model so the home row can reuse
 * the existing movie and TV presenters without a second mapper.
 */
public class MyListEntry {

    public static final String TYPE_MOVIE = "movie";
    public static final String TYPE_TV = "tv";

    public String mediaType = TYPE_MOVIE;
    public String tmdbId;
    public String title;
    public long addedAt;
    public Movie movie;
    public TvShow tvShow;

    public static MyListEntry of(Movie movie) {
        MyListEntry entry = new MyListEntry();
        entry.mediaType = TYPE_MOVIE;
        entry.tmdbId = movie.getId();
        entry.title = movie.getTitle();
        entry.movie = movie;
        entry.addedAt = System.currentTimeMillis();
        return entry;
    }

    public static MyListEntry of(TvShow show) {
        MyListEntry entry = new MyListEntry();
        entry.mediaType = TYPE_TV;
        entry.tmdbId = show.getId();
        entry.title = show.getName();
        entry.tvShow = show;
        entry.addedAt = System.currentTimeMillis();
        return entry;
    }

    public boolean isTv() {
        return TYPE_TV.equals(mediaType);
    }

    public Object item() {
        return isTv() ? tvShow : movie;
    }

    public static String keyFor(String mediaType, String tmdbId) {
        return mediaType + ":" + tmdbId;
    }
}
