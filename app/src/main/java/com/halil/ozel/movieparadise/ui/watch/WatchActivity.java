package com.halil.ozel.movieparadise.ui.watch;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.halil.ozel.movieparadise.R;
import com.halil.ozel.movieparadise.data.library.ContinueItem;
import com.halil.ozel.movieparadise.data.library.LibraryStore;

/**
 * Full-screen, chromeless playback of a CineSrc embed.
 *
 * <p>Everything the player reports (position, pauses, errors) comes back through
 * {@link PlayerBridge}. Position is written to {@link LibraryStore} every ten seconds and
 * whenever playback pauses or the screen closes.
 */
public class WatchActivity extends AppCompatActivity implements PlayerBridge.Listener {

    private static final String TAG = "WatchActivity";
    private static final long SAVE_INTERVAL_MS = 10_000L;
    private static final long FOCUS_DELAY_MS = 200L;

    private WebView webView;
    private FrameLayout webContainer;
    private FrameLayout fullscreenContainer;
    private View loadingOverlay;
    private View errorOverlay;
    private TextView errorMessage;
    private TextView reloadButton;
    private ProgressBar progressBar;

    private LibraryStore libraryStore;
    private String mediaType;
    private String tmdbId;
    private String title;
    private String posterPath;
    private int season;
    private int episode;
    private long resumeSeconds;

    private long positionMs;
    private long durationMs;
    private long lastSaveAt;
    private boolean pageFailed;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable saveTicker = new Runnable() {
        @Override
        public void run() {
            persistProgress();
            handler.postDelayed(this, SAVE_INTERVAL_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        setContentView(R.layout.activity_watch);
        hideSystemBars();

        webView = findViewById(R.id.watch_web_view);
        webContainer = findViewById(R.id.watch_web_container);
        fullscreenContainer = findViewById(R.id.watch_fullscreen);
        loadingOverlay = findViewById(R.id.watch_loading);
        errorOverlay = findViewById(R.id.watch_error);
        errorMessage = findViewById(R.id.watch_error_message);
        reloadButton = findViewById(R.id.watch_reload);
        progressBar = findViewById(R.id.watch_progress);

        libraryStore = LibraryStore.get(this);

        mediaType = getIntent().getStringExtra(PlaybackLauncher.EXTRA_MEDIA_TYPE);
        tmdbId = getIntent().getStringExtra(PlaybackLauncher.EXTRA_TMDB_ID);
        title = getIntent().getStringExtra(PlaybackLauncher.EXTRA_TITLE);
        posterPath = getIntent().getStringExtra(PlaybackLauncher.EXTRA_POSTER_PATH);
        season = getIntent().getIntExtra(PlaybackLauncher.EXTRA_SEASON, 0);
        episode = getIntent().getIntExtra(PlaybackLauncher.EXTRA_EPISODE, 0);

        if (TextUtils.isEmpty(mediaType)) {
            mediaType = ContinueItem.TYPE_MOVIE;
        }
        if (ContinueItem.TYPE_TV.equals(mediaType)) {
            if (season <= 0) {
                season = libraryStore.getLastSeason(tmdbId, 1);
            }
            if (episode <= 0) {
                episode = libraryStore.getLastEpisode(tmdbId, 1);
            }
        }

        ContinueItem saved = libraryStore.findProgress(mediaType, tmdbId);
        if (saved != null && resumeSeconds == 0L && matchesSavedEpisode(saved)) {
            resumeSeconds = saved.resumeSeconds();
        }

        configureWebView();

        reloadButton.setOnClickListener(v -> loadPlayer());
        findViewById(R.id.watch_retry).setOnClickListener(v -> loadPlayer());
        findViewById(R.id.watch_back).setOnClickListener(v -> finishPlayback());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                finishPlayback();
            }
        });

        if (TextUtils.isEmpty(tmdbId)) {
            showError(getString(R.string.watch_error_no_id));
        } else {
            loadPlayer();
        }
    }

    private boolean matchesSavedEpisode(ContinueItem saved) {
        if (!saved.isTv()) {
            return true;
        }
        return saved.season == season && saved.episode == episode;
    }

    private void hideSystemBars() {
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.hide(WindowInsetsCompat.Type.systemBars());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    private String buildUrl() {
        String host = libraryStore.isAlternateServerEnabled()
                ? PlaybackUrl.ALTERNATE_HOST : PlaybackUrl.HOST;
        if (ContinueItem.TYPE_TV.equals(mediaType)) {
            return PlaybackUrl.forEpisode(host, tmdbId, season, episode, resumeSeconds);
        }
        return PlaybackUrl.forMovie(host, tmdbId, resumeSeconds);
    }

    private void loadPlayer() {
        pageFailed = false;
        positionMs = 0L;
        durationMs = 0L;
        errorOverlay.setVisibility(View.GONE);
        loadingOverlay.setVisibility(View.VISIBLE);
        webView.setVisibility(View.VISIBLE);
        reloadButton.setVisibility(View.VISIBLE);
        String url = buildUrl();
        Log.d(TAG, "Loading " + url);
        webView.loadUrl(url);
        // The page owns the D-pad; the reload chip is reached with Up.
        webView.post(webView::requestFocus);
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void configureWebView() {
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        webView.setBackgroundColor(ContextCompat.getColor(this, R.color.black));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);

        webView.addJavascriptInterface(new PlayerBridge(this), PlayerBridge.JS_INTERFACE_NAME);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (fullscreenContainer.getChildCount() > 0) {
                    callback.onCustomViewHidden();
                    return;
                }
                fullscreenContainer.addView(view, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                fullscreenContainer.setVisibility(View.VISIBLE);
                webContainer.setVisibility(View.GONE);
                reloadButton.setVisibility(View.GONE);
            }

            @Override
            public void onHideCustomView() {
                fullscreenContainer.removeAllViews();
                fullscreenContainer.setVisibility(View.GONE);
                webContainer.setVisibility(View.VISIBLE);
                reloadButton.setVisibility(View.VISIBLE);
                if (webView != null) {
                    webView.requestFocus();
                }
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage message) {
                Log.d(TAG, message.message() + " @" + message.lineNumber());
                return true;
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                pageFailed = false;
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
                if (pageFailed) {
                    return;
                }
                loadingOverlay.setVisibility(View.GONE);
                view.evaluateJavascript(PlayerBridge.script(), null);
                // The page keeps the D-pad; Up from it reaches the Reload chip.
                view.postDelayed(view::requestFocus, FOCUS_DELAY_MS);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    pageFailed = true;
                    showError(getString(R.string.watch_error_body));
                }
            }
        });

        // Give the page the D-pad, and make the reload chip reachable from it.
        webView.setFocusable(true);
        webView.setFocusableInTouchMode(true);
        webView.setNextFocusUpId(R.id.watch_reload);
        webView.setNextFocusRightId(R.id.watch_reload);
    }

    private void showError(String message) {
        errorOverlay.setVisibility(View.VISIBLE);
        loadingOverlay.setVisibility(View.GONE);
        progressBar.setVisibility(View.GONE);
        if (!TextUtils.isEmpty(message)) {
            errorMessage.setText(message);
        }
        View retry = findViewById(R.id.watch_retry);
        retry.requestFocus();
    }

    private void finishPlayback() {
        if (webView != null) {
            webView.evaluateJavascript(PlayerBridge.pauseCommandScript(), null);
        }
        persistProgress();
        finish();
    }

    private void persistProgress() {
        if (TextUtils.isEmpty(tmdbId) || positionMs <= 0L) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        lastSaveAt = now;

        ContinueItem item = new ContinueItem();
        item.mediaType = ContinueItem.TYPE_TV.equals(mediaType)
                ? ContinueItem.TYPE_TV : ContinueItem.TYPE_MOVIE;
        item.tmdbId = tmdbId;
        item.title = title;
        item.posterPath = posterPath;
        item.season = season;
        item.episode = episode;
        item.positionMs = positionMs;
        item.durationMs = durationMs;
        libraryStore.saveProgress(item);

        if (item.isTv()) {
            libraryStore.saveLastEpisode(tmdbId, season, episode);
        }
    }

    // ---------------------------------------------------------------- bridge callbacks

    @Override
    public void onTimeUpdate(long newPositionMs, long newDurationMs) {
        runOnUiThread(() -> {
            positionMs = newPositionMs;
            if (newDurationMs > 0L) {
                durationMs = newDurationMs;
            }
            if (loadingOverlay.getVisibility() == View.VISIBLE) {
                loadingOverlay.setVisibility(View.GONE);
            }
            if (SystemClock.elapsedRealtime() - lastSaveAt >= SAVE_INTERVAL_MS) {
                persistProgress();
            }
        });
    }

    @Override
    public void onPauseCommand() {
        runOnUiThread(this::persistProgress);
    }

    @Override
    public void onPlaying() {
        runOnUiThread(() -> {
            loadingOverlay.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
        });
    }

    @Override
    public void onPlayerError(String message) {
        runOnUiThread(() -> {
            persistProgress();
            showError(getString(R.string.watch_error_body));
        });
    }

    // ---------------------------------------------------------------- lifecycle

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.onResume();
            webView.requestFocus();
        }
        handler.removeCallbacks(saveTicker);
        handler.postDelayed(saveTicker, SAVE_INTERVAL_MS);
    }

    @Override
    protected void onPause() {
        persistProgress();
        handler.removeCallbacks(saveTicker);
        if (webView != null) {
            webView.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (webView != null) {
            webView.removeJavascriptInterface(PlayerBridge.JS_INTERFACE_NAME);
            webView.stopLoading();
            webView.loadUrl("about:blank");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
