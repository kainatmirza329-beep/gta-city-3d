package com.gtacity3d.game;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** Hosts the single-file game in an immersive, accelerated Android WebView. */
public final class MainActivity extends Activity {
    private static final String GAME_URL = "https://kainatmirza329-beep.github.io/gta-city-3d/";
    private static final String APK_URL = "https://github.com/kainatmirza329-beep/gta-city-3d/raw/refs/heads/main/gta-city-3d.apk";
    private WebView gameView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUi();

        gameView = new WebView(this);
        gameView.setBackgroundColor(0xFF9AC8DC);
        gameView.setWebViewClient(new WebViewClient());
        gameView.setWebChromeClient(new WebChromeClient());
        WebSettings settings = gameView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);
        gameView.addJavascriptInterface(new ShareBridge(), "GtaShare");
        gameView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        setContentView(gameView);
        gameView.loadUrl("file:///android_asset/index.html");
    }

    private void hideSystemUi() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    /** Opens Android's native share chooser with the public game URL. */
    private final class ShareBridge {
        @JavascriptInterface
        public void share() {
            runOnUiThread(() -> {
                Intent send = new Intent(Intent.ACTION_SEND);
                send.setType("text/plain");
                send.putExtra(Intent.EXTRA_SUBJECT, "GTA Driving 3D · Dubai");
                send.putExtra(Intent.EXTRA_TEXT,
                        "Play online: " + GAME_URL + "\nDownload APK: " + APK_URL);
                startActivity(Intent.createChooser(send, "Share game link"));
            });
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }

    @Override
    protected void onDestroy() {
        if (gameView != null) {
            gameView.destroy();
            gameView = null;
        }
        super.onDestroy();
    }
}
