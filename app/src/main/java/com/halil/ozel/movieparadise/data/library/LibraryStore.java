package com.halil.ozel.movieparadise.data.library;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Small local data store for Continue Watching, My List, the last watched episode and the
 * settings values. SharedPreferences keeps the app dependency-free; every value is read and
 * written as JSON through the Gson instance that the network layer already ships.
 */
public final class LibraryStore {

    private static final String PREFS_NAME = "tvflix_local";
    private static final String KEY_CONTINUE = "continue_watching";
    private static final String KEY_MY_LIST = "my_list";
    private static final String KEY_LAST_SEASON = "last_season_";
    private static final String KEY_LAST_EPISODE = "last_episode_";
    private static final String KEY_ACCENT = "accent_index";
    private static final String KEY_ALT_SERVER = "alternate_server";
    private static final String KEY_TMDB_KEY = "tmdb_key_override";
    private static final String KEY_REVISION = "revision";

    private static final int MAX_CONTINUE_ITEMS = 20;
    /** Anything closer than a minute to the end counts as finished. */
    private static final long FINISHED_MARGIN_MS = 60_000L;

    private static final Type CONTINUE_LIST_TYPE =
            new TypeToken<List<ContinueItem>>() { }.getType();
    private static final Type MY_LIST_TYPE =
            new TypeToken<List<MyListEntry>>() { }.getType();

    private static LibraryStore instance;

    private final SharedPreferences preferences;
    private final Gson gson = new Gson();

    private LibraryStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized LibraryStore get(Context context) {
        if (instance == null) {
            instance = new LibraryStore(context);
        }
        return instance;
    }

    // ---------------------------------------------------------------- continue watching

    public synchronized void saveProgress(ContinueItem update) {
        if (update == null || update.tmdbId == null || update.positionMs <= 0L) {
            return;
        }
        List<ContinueItem> items = readContinue();
        boolean finished = update.durationMs > 0L
                && update.positionMs >= update.durationMs - FINISHED_MARGIN_MS;
        items.removeIf(item -> item.key().equals(update.key()));
        if (!finished) {
            update.updatedAt = System.currentTimeMillis();
            items.add(0, update);
        }
        while (items.size() > MAX_CONTINUE_ITEMS) {
            items.remove(items.size() - 1);
        }
        writeContinue(items);
        bumpRevision();
    }

    public synchronized List<ContinueItem> getContinueWatching() {
        List<ContinueItem> items = readContinue();
        items.sort((left, right) -> Long.compare(right.updatedAt, left.updatedAt));
        return items;
    }

    public synchronized ContinueItem findProgress(String mediaType, String tmdbId) {
        if (mediaType == null || tmdbId == null) {
            return null;
        }
        String key = mediaType + ":" + tmdbId;
        for (ContinueItem item : readContinue()) {
            if (key.equals(item.key())) {
                return item;
            }
        }
        return null;
    }

    public synchronized void removeProgress(String mediaType, String tmdbId) {
        List<ContinueItem> items = readContinue();
        String key = mediaType + ":" + tmdbId;
        items.removeIf(item -> item.key().equals(key));
        writeContinue(items);
        bumpRevision();
    }

    public synchronized void clearHistory() {
        preferences.edit().remove(KEY_CONTINUE).apply();
        bumpRevision();
    }

    // ---------------------------------------------------------------- my list

    public synchronized List<MyListEntry> getMyList() {
        String json = preferences.getString(KEY_MY_LIST, null);
        if (json == null) {
            return new ArrayList<>();
        }
        List<MyListEntry> items = gson.fromJson(json, MY_LIST_TYPE);
        if (items == null) {
            return new ArrayList<>();
        }
        items.sort((left, right) -> Long.compare(right.addedAt, left.addedAt));
        return items;
    }

    public synchronized boolean isInMyList(String mediaType, String tmdbId) {
        String key = MyListEntry.keyFor(mediaType, tmdbId);
        for (MyListEntry entry : getMyList()) {
            if (key.equals(MyListEntry.keyFor(entry.mediaType, entry.tmdbId))) {
                return true;
            }
        }
        return false;
    }

    /** Adds the entry when missing, removes it when present. Returns true when it was added. */
    public synchronized boolean toggleMyList(MyListEntry entry) {
        if (entry == null || entry.tmdbId == null) {
            return false;
        }
        List<MyListEntry> items = getMyList();
        String key = MyListEntry.keyFor(entry.mediaType, entry.tmdbId);
        boolean removed = false;
        for (Iterator<MyListEntry> iterator = items.iterator(); iterator.hasNext(); ) {
            MyListEntry existing = iterator.next();
            if (key.equals(MyListEntry.keyFor(existing.mediaType, existing.tmdbId))) {
                iterator.remove();
                removed = true;
            }
        }
        if (!removed) {
            items.add(entry);
        }
        writeMyList(items);
        bumpRevision();
        return !removed;
    }

    public synchronized void clearMyList() {
        preferences.edit().remove(KEY_MY_LIST).apply();
        bumpRevision();
    }

    // ---------------------------------------------------------------- last episode

    public synchronized void saveLastEpisode(String tvId, int season, int episode) {
        if (tvId == null) {
            return;
        }
        preferences.edit()
                .putInt(KEY_LAST_SEASON + tvId, season)
                .putInt(KEY_LAST_EPISODE + tvId, episode)
                .apply();
    }

    public synchronized int getLastSeason(String tvId, int fallback) {
        if (tvId == null) {
            return fallback;
        }
        return preferences.getInt(KEY_LAST_SEASON + tvId, fallback);
    }

    public synchronized int getLastEpisode(String tvId, int fallback) {
        if (tvId == null) {
            return fallback;
        }
        return preferences.getInt(KEY_LAST_EPISODE + tvId, fallback);
    }

    // ---------------------------------------------------------------- settings

    public synchronized int getAccentIndex() {
        return preferences.getInt(KEY_ACCENT, 0);
    }

    public synchronized void setAccentIndex(int index) {
        preferences.edit().putInt(KEY_ACCENT, index).apply();
    }

    public synchronized boolean isAlternateServerEnabled() {
        return preferences.getBoolean(KEY_ALT_SERVER, false);
    }

    public synchronized void setAlternateServerEnabled(boolean enabled) {
        preferences.edit().putBoolean(KEY_ALT_SERVER, enabled).apply();
    }

    public synchronized String getTmdbKeyOverride() {
        return preferences.getString(KEY_TMDB_KEY, "");
    }

    public synchronized void setTmdbKeyOverride(String key) {
        preferences.edit().putString(KEY_TMDB_KEY, key == null ? "" : key.trim()).apply();
    }

    /** Changes whenever Continue Watching or My List changes, so Home can skip needless work. */
    public synchronized long revision() {
        return preferences.getLong(KEY_REVISION, 0L);
    }

    private void bumpRevision() {
        preferences.edit().putLong(KEY_REVISION, revision() + 1L).apply();
    }

    // ---------------------------------------------------------------- json helpers

    private List<ContinueItem> readContinue() {
        String json = preferences.getString(KEY_CONTINUE, null);
        if (json == null) {
            return new ArrayList<>();
        }
        List<ContinueItem> items = gson.fromJson(json, CONTINUE_LIST_TYPE);
        return items == null ? new ArrayList<>() : items;
    }

    private void writeContinue(List<ContinueItem> items) {
        preferences.edit().putString(KEY_CONTINUE, gson.toJson(items, CONTINUE_LIST_TYPE)).apply();
    }

    private void writeMyList(List<MyListEntry> items) {
        Collections.reverse(items);
        preferences.edit().putString(KEY_MY_LIST, gson.toJson(items, MY_LIST_TYPE)).apply();
    }
}
