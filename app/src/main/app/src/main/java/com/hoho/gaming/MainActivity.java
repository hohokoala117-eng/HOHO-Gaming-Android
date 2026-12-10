package com.hoho.gaming;

import android.app.Activity;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.ByteArrayInputStream;

public class MainActivity extends Activity {
    private WebView webView;
    private EditText urlBox;
    private LinearLayout topBar;
    private boolean isFullScreen = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#121614"));

        topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setBackgroundColor(Color.parseColor("#1C221F"));
        topBar.setPadding(12, 12, 12, 12);
        topBar.setGravity(Gravity.CENTER_VERTICAL);

        TextView badge = new TextView(this);
        badge.setText(" ● GAME ");
        badge.setTextColor(Color.BLACK);
        badge.setBackgroundColor(Color.parseColor("#00E676"));
        badge.setPadding(14, 10, 14, 10);
        badge.setTextSize(12);
        topBar.addView(badge);

        urlBox = new EditText(this);
        urlBox.setText("https://poki.com");
        urlBox.setTextColor(Color.parseColor("#00E676"));
        urlBox.setBackgroundColor(Color.parseColor("#121614"));
        urlBox.setSingleLine(true);
        urlBox.setTextSize(13);
        LinearLayout.LayoutParams urlParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        urlParams.setMargins(12, 0, 12, 0);
        urlBox.setLayoutParams(urlParams);
        urlBox.setOnEditorActionListener((v, actionId, event) -> {
            loadUrl(urlBox.getText().toString());
            return true;
        });
        topBar.addView(urlBox);

        Button btn3D = makeBtn("3D", "#00FFFF");
        btn3D.setOnClickListener(v -> loadUrl("https://webglsamples.org"));
        topBar.addView(btn3D);

        Button btnFull = makeBtn("FULL", "#FFD700");
        btnFull.setOnClickListener(v -> toggleFullScreen());
        topBar.addView(btnFull);

        root.addView(topBar);

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setMediaPlaybackRequiresUserGesture(false);
        ws.setCacheMode(WebSettings.LOAD_DEFAULT);
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                urlBox.setText(url);
            }
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                String u = request.getUrl().toString().toLowerCase();
                if (u.contains("doubleclick") || u.contains("googlesyndication") || u.contains("adservice")) {
                    return new WebResourceResponse("text/plain", "utf-8", new ByteArrayInputStream("".getBytes()));
                }
                return super.shouldInterceptRequest(view, request);
            }
        });
        webView.setWebChromeClient(new WebChromeClient());
        webView.loadUrl("https://poki.com");

        root.addView(webView, new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    private Button makeBtn(String text, String colorHex) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.parseColor(colorHex));
        b.setBackgroundColor(Color.parseColor("#26302B"));
        b.setTextSize(11);
        b.setPadding(16, 8, 16, 8);
        return b;
    }

    private void loadUrl(String input) {
        String url = input.trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = url.contains(".") ? "https://" + url : "https://google.com" + Uri.encode(url);
        }
        webView.loadUrl(url);
    }

    private void toggleFullScreen() {
        isFullScreen = !isFullScreen;
        topBar.setVisibility(isFullScreen ? View.GONE : View.VISIBLE);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (isFullScreen) { toggleFullScreen(); return true; }
            if (webView.canGoBack()) { webView.goBack(); return true; }
        }
        return super.onKeyDown(keyCode, event);
    }
}
