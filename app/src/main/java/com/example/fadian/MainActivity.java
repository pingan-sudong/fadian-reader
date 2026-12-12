package com.example.fadian;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setDatabaseEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setMediaPlaybackRequiresUserGesture(false);

        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new JsBridge(this), "Android");

        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        // 让网页自己处理返回（搜索面板等），否则退出
        web.evaluateJavascript(
            "(function(){var p=document.getElementById('searchPanel');" +
            "if(p&&p.style.display==='block'){document.getElementById('spClose').click();return 'handled';}return 'none';})()",
            value -> {
                if (!"\"handled\"".equals(value)) {
                    MainActivity.super.onBackPressed();
                }
            });
    }

    public static class JsBridge {
        private final Context ctx;
        JsBridge(Context c) { this.ctx = c; }

        // 保存 PDF（从 assets 复制到 Download）
        @JavascriptInterface
        public void savePdf() {
            new Thread(() -> {
                try {
                    InputStream in = ctx.getAssets().open("book.pdf");
                    String name = "最高人民法院民法典合同编通则司法解释理解与适用.pdf";
                    Uri uri = saveToDownload(name, in, "application/pdf");
                    notifyDone(name, uri);
                } catch (Exception e) {
                    toast("PDF 保存失败：" + e.getMessage());
                }
            }).start();
        }

        // 保存 MD（JS 传入完整文本）
        @JavascriptInterface
        public void saveMd(String content) {
            new Thread(() -> {
                try {
                    InputStream in = new java.io.ByteArrayInputStream(
                            content.getBytes(StandardCharsets.UTF_8));
                    String name = "最高人民法院民法典合同编通则司法解释理解与适用.md";
                    Uri uri = saveToDownload(name, in, "text/markdown");
                    notifyDone(name, uri);
                } catch (Exception e) {
                    toast("MD 保存失败：" + e.getMessage());
                }
            }).start();
        }

        private Uri saveToDownload(String name, InputStream in, String mime) throws Exception {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
                cv.put(MediaStore.MediaColumns.RELATIVE_PATH,
                        Environment.DIRECTORY_DOWNLOADS);
                Uri uri = ctx.getContentResolver().insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("无法创建下载文件");
                try (OutputStream out = ctx.getContentResolver().openOutputStream(uri)) {
                    copy(in, out);
                }
                return uri;
            } else {
                File dir = Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS);
                if (!dir.exists()) dir.mkdirs();
                File f = new File(dir, name);
                try (OutputStream out = new FileOutputStream(f)) {
                    copy(in, out);
                }
                android.media.MediaScannerConnection.scanFile(ctx,
                        new String[]{f.getAbsolutePath()}, null, null);
                return Uri.fromFile(f);
            }
        }

        private void copy(InputStream in, OutputStream out) throws Exception {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
        }

        private void notifyDone(String name, Uri uri) {
            ((Activity) ctx).runOnUiThread(() -> {
                Toast.makeText(ctx, "已保存到下载目录：" + name, Toast.LENGTH_LONG).show();
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setDataAndType(uri, "application/pdf");
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                // 不强制打开，仅提示
            });
        }

        private void toast(String msg) {
            ((Activity) ctx).runOnUiThread(() ->
                    Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show());
        }
    }
}
