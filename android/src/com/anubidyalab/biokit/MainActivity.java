package com.anubidyalab.biokit;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

/** Shows the bundled BioKit page and lets it open the camera or gallery. */
public class MainActivity extends Activity {
    private static final int PICK_PHOTO = 1;
    private static final String HOME = "file:///android_asset/index.html";
    private WebView web;
    private ValueCallback<Uri[]> pending;
    private Uri cameraUri;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings settings = web.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                if (url.startsWith("file:///android_asset/")) return false;
                if (url.startsWith("https://")) { // reference links open in the phone's browser
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (RuntimeException e) {
                        Toast.makeText(MainActivity.this, "No browser found", Toast.LENGTH_SHORT).show();
                    }
                }
                return true; // the app itself stays on its own page
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (pending != null) pending.onReceiveValue(null);
                pending = callback;
                openPhotoChooser();
                return true;
            }
        });
        setContentView(web);
        web.loadUrl(HOME);
    }

    private void openPhotoChooser() {
        Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("image/*");
        Intent chooser = Intent.createChooser(pick, "Plate photo");
        cameraUri = null;
        if (Build.VERSION.SDK_INT >= 29) { // camera without any storage permission
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, "biokit_plate_" + System.currentTimeMillis() + ".jpg");
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            cameraUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
            if (cameraUri != null) {
                Intent shot = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                shot.putExtra(MediaStore.EXTRA_OUTPUT, cameraUri);
                shot.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
                chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[] { shot });
            }
        }
        try {
            startActivityForResult(chooser, PICK_PHOTO);
        } catch (RuntimeException e) {
            finishPick(null, false);
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_PHOTO) return;
        Uri photo = null;
        boolean fromCamera = false;
        if (result == RESULT_OK) {
            if (data != null && data.getData() != null) {
                photo = data.getData();
            } else if (cameraUri != null) {
                photo = cameraUri;
                fromCamera = true;
            }
        }
        finishPick(photo, fromCamera);
    }

    private void finishPick(Uri photo, boolean fromCamera) {
        if (cameraUri != null && !fromCamera) getContentResolver().delete(cameraUri, null, null);
        cameraUri = null;
        if (pending != null) pending.onReceiveValue(photo == null ? null : new Uri[] { photo });
        pending = null;
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }

    private class Bridge {
        @JavascriptInterface
        public void copy(final String text) {
            runOnUiThread(new Runnable() {
                public void run() {
                    ClipboardManager board = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                    board.setPrimaryClip(ClipData.newPlainText("BioKit", text));
                }
            });
        }

        @JavascriptInterface
        public void keepAwake(final boolean on) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }
    }
}
