package com.halil.ozel.movieparadise.ui.watch;

/**
 * Builds the CineSrc embed URLs. Pure Java, so the URL contract is unit tested.
 *
 * <p>Movie: {@code https://cinesrc.st/embed/movie/{tmdbId}}
 * <br>TV: {@code https://cinesrc.st/embed/tv/{tmdbId}?s={season}&e={episode}}
 */
public final class PlaybackUrl {

    public static final String HOST = "https://cinesrc.st";
    /** Fallback origin used when the "alternate server" setting is on. */
    public static final String ALTERNATE_HOST = "https://www.cinesrc.st";

    private static final String COMMON_PARAMS =
            "color=%23e50914&autoplay=true&autonext=true&seek=10&back=close&continueprompt=true";

    private PlaybackUrl() {
    }

    public static String forMovie(String tmdbId, long resumeSeconds) {
        return build(HOST, false, tmdbId, 0, 0, resumeSeconds);
    }

    public static String forMovie(String host, String tmdbId, long resumeSeconds) {
        return build(host, false, tmdbId, 0, 0, resumeSeconds);
    }

    public static String forEpisode(String tmdbId, int season, int episode, long resumeSeconds) {
        return build(HOST, true, tmdbId, season, episode, resumeSeconds);
    }

    public static String forEpisode(String host, String tmdbId, int season, int episode,
                                    long resumeSeconds) {
        return build(host, true, tmdbId, season, episode, resumeSeconds);
    }

    private static String build(String host, boolean tv, String tmdbId, int season, int episode,
                                long resumeSeconds) {
        String base = (host == null || host.isEmpty()) ? HOST : host;
        StringBuilder url = new StringBuilder(base).append("/embed/");
        url.append(tv ? "tv/" : "movie/").append(tmdbId == null ? "" : tmdbId).append('?');
        if (tv) {
            url.append("s=").append(season).append("&e=").append(episode).append('&');
        }
        url.append(COMMON_PARAMS);
        if (resumeSeconds > 0L) {
            url.append("&t=").append(resumeSeconds);
        }
        return url.toString();
    }
}
