package com.halil.ozel.movieparadise.ui.watch;

import android.webkit.JavascriptInterface;

import org.json.JSONObject;

import java.util.Locale;

/**
 * Bridge between the CineSrc page and the app.
 *
 * <p>The page reports playback through {@code postMessage} events named
 * {@code cinesrc:timeupdate}, {@code cinesrc:error}, {@code cinesrc:pause} and so on.
 * {@link #script()} installs a listener that forwards those events (and plain HTML5
 * {@code <video>} events) to {@link #postMessage(String)}.
 */
public final class PlayerBridge {

    public static final String JS_INTERFACE_NAME = "AndroidPlayer";

    public interface Listener {
        void onTimeUpdate(long positionMs, long durationMs);

        void onPauseCommand();

        void onPlaying();

        void onPlayerError(String message);
    }

    private final Listener listener;

    public PlayerBridge(Listener listener) {
        this.listener = listener;
    }

    @JavascriptInterface
    public void postMessage(String payload) {
        if (payload == null || payload.isEmpty() || listener == null) {
            return;
        }
        JSONObject json;
        try {
            json = new JSONObject(payload);
        } catch (Exception ignored) {
            return;
        }
        String type = normalizeType(json.optString("type", ""));
        if (type.isEmpty()) {
            return;
        }
        switch (type) {
            case "timeupdate":
            case "progress":
                double position = json.optDouble("currentTime", Double.NaN);
                if (Double.isNaN(position)) {
                    position = json.optDouble("position", Double.NaN);
                }
                double duration = json.optDouble("duration", 0d);
                if (!Double.isNaN(position) && position >= 0d) {
                    listener.onTimeUpdate((long) (position * 1000d),
                            duration > 0d ? (long) (duration * 1000d) : 0L);
                }
                break;
            case "pause":
            case "paused":
                listener.onPauseCommand();
                break;
            case "play":
            case "playing":
                listener.onPlaying();
                break;
            case "error":
                listener.onPlayerError(json.optString("message", ""));
                break;
            default:
                break;
        }
    }

    static String normalizeType(String raw) {
        if (raw == null) {
            return "";
        }
        String type = raw.trim().toLowerCase(Locale.US);
        if (type.startsWith("cinesrc:")) {
            type = type.substring("cinesrc:".length());
        } else if (type.startsWith("cinesrc.")) {
            type = type.substring("cinesrc.".length());
        }
        return type;
    }

    /** Injected on every page finish. Safe to run more than once. */
    public static String script() {
        return "(function(){"
                + "if(window.__tvflixBridge){return;}window.__tvflixBridge=true;"
                + "function send(p){try{window." + JS_INTERFACE_NAME
                + ".postMessage(JSON.stringify(p));}catch(e){}}"
                + "function normalize(data){"
                + "if(typeof data==='string'){try{data=JSON.parse(data);}catch(e){return null;}}"
                + "if(!data||typeof data!=='object'){return null;}"
                + "if(data.data&&typeof data.data==='object'&&!data.type&&!data.event){data=data.data;}"
                + "var t=data.type||data.event||data.name||'';"
                + "if(typeof t!=='string'||!t){return null;}"
                + "var c=t.replace(/^cinesrc[.:]/i,'').toLowerCase();"
                + "if(!c){return null;}"
                + "var out={type:c};"
                + "if(data.currentTime!=null){out.currentTime=data.currentTime;}"
                + "if(data.duration!=null){out.duration=data.duration;}"
                + "if(data.message!=null){out.message=String(data.message);}"
                + "return out;}"
                + "function handle(e){var p=normalize(e&&e.data);if(p){send(p);}}"
                + "window.addEventListener('message',handle,false);"
                + "document.addEventListener('message',handle,false);"
                // The page turns subtitles on by itself and draws them over the middle of the
                // picture. Keep them off: hide the caption layer and any showing text track.
                + "function muteCaptions(){"
                + "var v=document.querySelector('video');"
                + "if(v&&v.textTracks){for(var i=0;i<v.textTracks.length;i++){"
                + "var t=v.textTracks[i];if(t&&t.mode==='showing'){t.mode='hidden';}}}"
                + "}"
                + "function hideCues(){"
                + "if(document.getElementById('tvflix-no-captions')){return;}"
                + "if(!document.head){return;}"
                + "var s=document.createElement('style');s.id='tvflix-no-captions';"
                + "s.textContent=\"video::cue{visibility:hidden!important}"
                + "[class*='subtitle'],[class*='caption'],"
                + ".vjs-text-track-display,.shaka-text-container,.plyr__captions{display:none!important}\";"
                + "document.head.appendChild(s);}"
                + "hideCues();muteCaptions();setInterval(muteCaptions,2000);"
                + "var v=document.querySelector('video');"
                + "if(v){v.addEventListener('timeupdate',function(){"
                + "if(v.duration>0){send({type:'timeupdate',currentTime:v.currentTime,duration:v.duration});}});"
                + "v.addEventListener('pause',function(){send({type:'pause'});});"
                + "v.addEventListener('playing',function(){send({type:'play'});});"
                + "v.addEventListener('error',function(){send({type:'error',message:'video element error'});});}"
                + "})();";
    }

    /** Asks the player to start. Falls back to the video element when the page ignores it. */
    public static String playScript() {
        return commandPrefix("play") + "try{var v=document.querySelector('video');if(v&&v.paused){v.play();}}catch(e){}" + commandSuffix();
    }

    /** Asks the player to pause. */
    public static String pauseScript() {
        return commandPrefix("pause") + "try{var v=document.querySelector('video');if(v&&!v.paused){v.pause();}}catch(e){}" + commandSuffix();
    }

    /** Jumps the player forward or back by {@code seconds}. */
    public static String seekScript(int seconds) {
        return commandPrefix("seek", "[" + seconds + "]")
                + "try{var v=document.querySelector('video');"
                + "if(v&&v.duration>0){v.currentTime=Math.max(0,Math.min(v.duration,v.currentTime+("
                + seconds + ")));}}catch(e){}"
                + commandSuffix();
    }

    private static String commandPrefix(String command) {
        return commandPrefix(command, "[]");
    }

    private static String commandPrefix(String command, String args) {
        return "(function(){var m={type:'cinesrc:command',command:'" + command + "',args:" + args + "};"
                + "try{window.postMessage(m,'*');}catch(e){}"
                + "try{var f=document.querySelector('iframe');"
                + "if(f&&f.contentWindow){f.contentWindow.postMessage(m,'*');}}catch(e){}";
    }

    private static String commandSuffix() {
        return "})();";
    }

    /** Message that asks the page to pause before the activity closes. */
    public static String pauseCommandScript() {
        return "(function(){var m={type:'cinesrc:command',command:'pause'};"
                + "try{window.postMessage(m,'*');}catch(e){}"
                + "try{var f=document.querySelector('iframe');"
                + "if(f&&f.contentWindow){f.contentWindow.postMessage(m,'*');}}catch(e){}"
                + "try{var v=document.querySelector('video');if(v){v.pause();}}catch(e){}"
                + "})();";
    }
}
