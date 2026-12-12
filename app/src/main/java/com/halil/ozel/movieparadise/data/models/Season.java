package com.halil.ozel.movieparadise.data.models;

import com.google.gson.annotations.SerializedName;

/**
 * One season of a TV show, as returned inside the {@code /tv/{id}} details payload.
 */
public class Season {

    @SerializedName("season_number")
    private int seasonNumber;

    private String name;

    @SerializedName("episode_count")
    private int episodeCount;

    @SerializedName("poster_path")
    private String posterPath;

    @SerializedName("air_date")
    private String airDate;

    private String overview;

    public int getSeasonNumber() {
        return seasonNumber;
    }

    public String getName() {
        return name;
    }

    public int getEpisodeCount() {
        return episodeCount;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getAirDate() {
        return airDate;
    }

    public String getOverview() {
        return overview;
    }

    /** Specials use season number 0 and cannot be requested like a normal season. */
    public boolean isPlayable() {
        return seasonNumber > 0 && episodeCount > 0;
    }
}
