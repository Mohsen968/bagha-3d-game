package com.mohsen.instasave;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.chaquo.python.Python;
import com.chaquo.python.android.AndroidPlatform;
import com.chaquo.python.PyObject;
import org.json.JSONObject;
import java.util.Iterator;

public class MainActivity extends Activity {
    private WebView web;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        if (!Python.isStarted()) Python.start(new AndroidPlatform(this));
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new AppBridge(this), "InstaSave");
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }

    public static class AppBridge {
        private final Context context;
        AppBridge(Context c) { context = c; }

        @JavascriptInterface public String extract(String instagramUrl) {
            try {
                PyObject module = Python.getInstance().getModule("insta_downloader");
                return module.callAttr("extract_media", instagramUrl).toString();
            } catch (Exception e) {
                JSONObject out = new JSONObject();
                try {
                    out.put("error", "استخراج ناموفق بود. ممکن است اینستاگرام دسترسی ناشناس را محدود کرده باشد.");
                    out.put("detail", e.getMessage() == null ? "unknown" : e.getMessage());
                } catch (Exception ignored) {}
                return out.toString();
            }
        }

        @JavascriptInterface public void download(String url, String filename, String headersJson) {
            try {
                Uri uri = Uri.parse(url);
                if (!"https".equalsIgnoreCase(uri.getScheme())) {
                    Toast.makeText(context, "فقط لینک امن HTTPS مجاز است", Toast.LENGTH_LONG).show();
                    return;
                }
                DownloadManager.Request req = new DownloadManager.Request(uri);
                try {
                    JSONObject headers = new JSONObject(headersJson == null ? "{}" : headersJson);
                    Iterator<String> keys = headers.keys();
                    while (keys.hasNext()) {
                        String key = keys.next();
                        req.addRequestHeader(key, headers.optString(key));
                    }
                } catch (Exception ignored) {}
                String safeName = (filename == null || filename.trim().isEmpty())
                    ? "instasave-media.mp4"
                    : filename.replaceAll("[^a-zA-Z0-9._-]", "_");
                req.setTitle(safeName);
                req.setDescription("InstaSave · در حال ذخیره فایل...");
                req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName);
                DownloadManager dm = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
                dm.enqueue(req);
                Toast.makeText(context, "دانلود به پوشه Downloads اضافه شد", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(context, "شروع دانلود ناموفق بود", Toast.LENGTH_LONG).show();
            }
        }
    }
}