package com.halil.ozel.movieparadise.ui.watch;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PlaybackUrlTest {

    @Test
    public void movieUrlCarriesEveryRequiredParameter() {
        String url = PlaybackUrl.forMovie("550", 0);

        assertTrue(url.startsWith("https://cinesrc.st/embed/movie/550?"));
        assertTrue(url.contains("color=%23e50914"));
        assertTrue(url.contains("autoplay=true"));
        assertTrue(url.contains("autonext=true"));
        assertTrue(url.contains("seek=10"));
        assertTrue(url.contains("back=close"));
        assertTrue(url.contains("continueprompt=true"));
        assertFalse(url.contains("&t="));
    }

    @Test
    public void episodeUrlCarriesSeasonAndEpisode() {
        String url = PlaybackUrl.forEpisode("1399", 2, 3, 0);

        assertTrue(url.startsWith("https://cinesrc.st/embed/tv/1399?"));
        assertTrue(url.contains("s=2&e=3&"));
    }

    @Test
    public void resumePositionIsAppendedOnlyWhenKnown() {
        assertTrue(PlaybackUrl.forMovie("550", 123).endsWith("&t=123"));
        assertFalse(PlaybackUrl.forEpisode("1399", 1, 1, 0).contains("&t="));
    }

    @Test
    public void alternateHostIsUsedWhenRequested() {
        String url = PlaybackUrl.forMovie(PlaybackUrl.ALTERNATE_HOST, "550", 42);

        assertTrue(url.startsWith("https://www.cinesrc.st/embed/movie/550?"));
        assertTrue(url.endsWith("&t=42"));
        assertEquals("https://cinesrc.st", PlaybackUrl.HOST);
    }
}
