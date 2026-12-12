package com.halil.ozel.movieparadise.data.models;

import com.google.gson.annotations.SerializedName;

/**
 * One episode of a season, as returned by {@code /tv/{id}/season/{number}}.
 */
public class Episode {

    @SerializedName("episode_number")
    private int episodeNumber;

    @SerializedName("season_number")
    private int seasonNumber;

    private String name;
    private String overview;

    @SerializedName("still_path")
    private String stillPath;

    private Integer runtime;

    @SerializedName("air_date")
    private String airDate;

    public int getEpisodeNumber() {
        return episodeNumber;
    }

    public int getSeasonNumber() {
        return seasonNumber;
    }

    public String getName() {
        return name;
    }

    public String getOverview() {
        return overview;
    }

    public String getStillPath() {
        return stillPath;
    }

    public int getRuntime() {
        return runtime == null ? 0 : runtime;
    }

    public String getAirDate() {
        return airDate;
    }
}
