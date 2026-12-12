package com.halil.ozel.movieparadise.data.library;

/**
 * One "Continue Watching" entry. Stored as JSON in {@link LibraryStore}.
 */
public class ContinueItem {

    public static final String TYPE_MOVIE = "movie";
    public static final String TYPE_TV = "tv";

    public String mediaType = TYPE_MOVIE;
    public String tmdbId;
    public String title;
    public String posterPath;
    public String backdropPath;
    public int season;
    public int episode;
    public long positionMs;
    public long durationMs;
    public long updatedAt;

    public boolean isTv() {
        return TYPE_TV.equals(mediaType);
    }

    public String key() {
        return mediaType + ":" + tmdbId;
    }

    /** Resume position in whole seconds, or 0 when the user has not really started. */
    public long resumeSeconds() {
        long seconds = positionMs / 1000L;
        return seconds > 5L ? seconds : 0L;
    }

    /** Percent watched, 0-100. */
    public int progressPercent() {
        if (durationMs <= 0L) {
            return 0;
        }
        int percent = (int) Math.round(positionMs * 100.0 / durationMs);
        return Math.max(0, Math.min(100, percent));
    }
}
