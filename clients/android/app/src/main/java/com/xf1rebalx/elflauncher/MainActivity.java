package com.xf1rebalx.elflauncher;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.WindowInsets;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/** Elf Launcher for Android: asks for the PS5 IP once, opens http://<ip>:1000,
 *  and falls back to the bundled page when the console can't be reached.
 *  Long-press anywhere to change the IP. */
public class MainActivity extends Activity {
    static final String PORT = "1000";
    static final String OFFLINE = "file:///android_asset/web/index.html";
    WebView web;
    SharedPreferences prefs;
    String consoleBase = "";

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        prefs = getSharedPreferences("elf", MODE_PRIVATE);
        web = new WebView(this);
        /* A WebView ignores its own padding, so pad a plain container around it. */
        final FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0B1220);
        root.addView(web, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        /* Android 15 draws apps edge to edge: keep the page clear of the status bar,
           the navigation bar, the camera cutout and the keyboard. */
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = ins.getInsets(WindowInsets.Type.systemBars()
                    | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            } else {
                v.setPadding(ins.getSystemWindowInsetLeft(), ins.getSystemWindowInsetTop(),
                    ins.getSystemWindowInsetRight(), ins.getSystemWindowInsetBottom());
            }
            return ins;
        });
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl(); String us = u.toString();
                if (us.startsWith("file:///android_asset/") || (!consoleBase.isEmpty() && us.startsWith(consoleBase))) return false;
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { /* no browser */ }
                return true;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame() && !consoleBase.isEmpty() && r.getUrl().toString().startsWith(consoleBase)) goOffline();
            }
        });
        /* Long-press on empty page space changes the IP; on text, links,
           images and inputs the WebView keeps its own long-press. */
        web.setOnLongClickListener(v -> {
            if (web.getHitTestResult().getType() != WebView.HitTestResult.UNKNOWN_TYPE) return false;
            askIp();
            return true;
        });
        String ip = prefs.getString("ip", "");
        if (ip.isEmpty()) askIp(); else connect(ip);
    }

    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    static String host(String in) {
        String s = in.trim().replaceFirst("^https?://", "");
        int i = s.indexOf('/'); if (i >= 0) s = s.substring(0, i);
        if (s.isEmpty()) return "";
        return s.contains(":") ? s : s + ":" + PORT;
    }

    void askIp() {
        final EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        et.setHint("192.168.1.50");
        et.setText(prefs.getString("ip", ""));
        new AlertDialog.Builder(this)
            .setTitle("PS5 IP address")
            .setMessage("Run Elf Launcher on the PS5, then enter the console's IP. Long-press anywhere later to change it.")
            .setView(et)
            .setPositiveButton("Connect", (d, w) -> {
                String ip = et.getText().toString().trim();
                prefs.edit().putString("ip", ip).apply();
                connect(ip);
            })
            .setNegativeButton("Offline", (d, w) -> goOffline())
            .setCancelable(false)
            .show();
    }

    void connect(String ip) {
        final String hp = host(ip);
        if (hp.isEmpty()) { goOffline(); return; }
        consoleBase = "http://" + hp + "/";
        new Thread(() -> {
            boolean ok;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(consoleBase + "version").openConnection();
                c.setConnectTimeout(3000); c.setReadTimeout(3000);
                /* Must be Elf Launcher's /version JSON, not any web server. */
                ok = false;
                if (c.getResponseCode() == 200) {
                    byte[] buf = new byte[1024];
                    int n = 0, r;
                    try (InputStream in = c.getInputStream()) {
                        while (n < buf.length && (r = in.read(buf, n, buf.length - n)) > 0) n += r;
                    }
                    String body = new String(buf, 0, n, "UTF-8");
                    ok = body.contains("\"ok\":true") && body.contains("\"app\":");
                }
                c.disconnect();
            } catch (Exception e) { ok = false; }
            final boolean up = ok;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return; // closed while probing
                if (up) web.loadUrl(consoleBase); else goOffline();
            });
        }).start();
    }

    void goOffline() {
        Toast.makeText(this, "Console not reachable, showing the offline page. Long-press to change the IP.", Toast.LENGTH_LONG).show();
        web.loadUrl(OFFLINE);
    }
}
