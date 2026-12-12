package com.halil.ozel.movieparadise.data.models;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Response of {@code /tv/{id}/season/{number}}.
 */
public class SeasonResponse {

    @SerializedName("season_number")
    private int seasonNumber;

    private String name;

    @SerializedName("poster_path")
    private String posterPath;

    private String overview;

    private List<Episode> episodes;

    public int getSeasonNumber() {
        return seasonNumber;
    }

    public String getName() {
        return name;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public String getOverview() {
        return overview;
    }

    public List<Episode> getEpisodes() {
        return episodes;
    }
}
