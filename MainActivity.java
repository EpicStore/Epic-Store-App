package com.epicstore.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://www.epicstore-key.com";
    private WebView webView;
    private LinearLayout offlineView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
        }

        FrameLayout root = new FrameLayout(this);
        webView = new WebView(this);
        offlineView = createOfflineView();
        root.addView(webView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(offlineView, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        if (Build.VERSION.SDK_INT >= 21) s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        CookieManager.getInstance().setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= 21) CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url == null) return false;
                if (url.startsWith("tel:") || url.startsWith("mailto:") || url.startsWith("whatsapp:") || url.startsWith("tg:") || url.startsWith("intent:")) {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
                    return true;
                }
                view.loadUrl(url); // Payment links open inside app
                return true;
            }
            @Override public void onPageFinished(WebView view, String url) { showOffline(false); }
            @Override public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                if (!isOnline()) showOffline(true);
            }
        });

        loadHome();
    }

    private void loadHome() {
        if (isOnline()) { showOffline(false); webView.loadUrl(HOME_URL); }
        else showOffline(true);
    }

    private LinearLayout createOfflineView() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(50, 50, 50, 50);
        box.setBackgroundColor(Color.WHITE);
        ImageView logo = new ImageView(this);
        logo.setImageResource(getResources().getIdentifier("splash_logo", "drawable", getPackageName()));
        box.addView(logo, new LinearLayout.LayoutParams(260, 260));
        TextView title = new TextView(this);
        title.setText("No Internet Connection");
        title.setTextSize(22); title.setTextColor(Color.BLACK); title.setGravity(Gravity.CENTER); title.setPadding(0,25,0,10);
        box.addView(title);
        TextView msg = new TextView(this);
        msg.setText("Please check your connection and try again.");
        msg.setTextSize(15); msg.setTextColor(Color.DKGRAY); msg.setGravity(Gravity.CENTER);
        box.addView(msg);
        Button retry = new Button(this);
        retry.setText("Retry"); retry.setOnClickListener(v -> loadHome());
        box.addView(retry);
        box.setVisibility(View.GONE);
        return box;
    }

    private void showOffline(boolean show) { offlineView.setVisibility(show ? View.VISIBLE : View.GONE); webView.setVisibility(show ? View.GONE : View.VISIBLE); }

    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager)getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm == null ? null : cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack(); else super.onBackPressed();
    }
}
