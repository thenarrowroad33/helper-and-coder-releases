package com.helperandcoder.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.view.WindowManager;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final String APP_URL = "https://helper-and-coder-hosted.onrender.com";
    private static final String APP_HOST = "helper-and-coder-hosted.onrender.com";
    private static final int FILE_REQ = 1001;
    private ValueCallback<Uri[]> filePathCallback;
    private WebView web;

    private static final String OFFLINE_PAGE =
        "<html><head><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">" +
        "<style>body{margin:0;background:#fffdf6;color:#2b2620;font-family:Georgia,serif;text-align:center;padding:34vh 24px 0}" +
        ".star{font-size:13px;letter-spacing:4px;color:#c9a44b}.msg{font-size:20px;margin:18px 0 8px}" +
        ".sub{font-size:15px;color:#8a7c5f;line-height:1.5}.btn{display:inline-block;margin-top:24px;padding:12px 24px;" +
        "background:linear-gradient(180deg,#fff3c4,#f5d76e);border:1px solid #d4af37;border-radius:10px;color:#2b2212;" +
        "text-decoration:none;font-weight:bold;letter-spacing:1px;text-transform:uppercase;font-size:13px}</style></head>" +
        "<body><div class=\"star\">&#10022; HELPER AND CODER &#10022;</div>" +
        "<p class=\"msg\">Could not reach Helper And Coder.</p>" +
        "<p class=\"sub\">Check your internet connection. The free server may be waking up. Wait a moment and try again.</p>" +
        "<a class=\"btn\" href=\"" + APP_URL + "\">Retry</a></body></html>";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.WHITE);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        web = new WebView(this);
        web.setBackgroundColor(Color.WHITE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String host = uri.getHost();
                if (host != null && (host.equals(APP_HOST) || host.endsWith(".onrender.com"))) {
                    return false;
                }
                if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    } catch (Exception ignored) {
                    }
                    return true;
                }
                return true;
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request.isForMainFrame()) {
                    view.loadDataWithBaseURL(APP_URL + "/", OFFLINE_PAGE, "text/html", "utf-8", null);
                }
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                request.deny();
            }

            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView temp = new WebView(MainActivity.this);
                temp.setWebViewClient(new WebViewClient() {
                    @Override
                    public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                        Uri uri = req.getUrl();
                        String host = uri.getHost();
                        if (host != null && (host.equals(APP_HOST) || host.endsWith(".onrender.com"))) {
                            web.loadUrl(uri.toString());
                        } else if ("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) {
                            try {
                                startActivity(new Intent(Intent.ACTION_VIEW, uri));
                            } catch (Exception ignored) {
                            }
                        }
                        return true;
                    }
                });
                WebView.WebViewTransport transport = (WebView.WebViewTransport) resultMsg.obj;
                transport.setWebView(temp);
                resultMsg.sendToTarget();
                return true;
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent i = params.createIntent();
                try {
                    startActivityForResult(i, FILE_REQ);
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
                return true;
            }
        });

        setContentView(web);
        web.loadUrl(APP_URL + "/");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == FILE_REQ) {
            ValueCallback<Uri[]> cb = filePathCallback;
            filePathCallback = null;
            if (cb == null) {
                super.onActivityResult(requestCode, resultCode, data);
                return;
            }
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                result = new Uri[] { data.getData() };
            }
            cb.onReceiveValue(result);
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
