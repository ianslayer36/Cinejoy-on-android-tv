package com.example.cinejoytv;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcel;
import android.os.SystemClock;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Collections;

public class MainActivity extends Activity {
    private static final String HOME_URL = "https://cinejoy.pk/";
    private static final String STATE_FILE = "webview-state.bin";
    private static final long LONG_PRESS_MS = 600;

    private WebView webView;
    private FrameLayout root;
    private View customView;
    private WebChromeClient.CustomViewCallback customViewCallback;
    private CursorView cursor;
    private String script;
    private boolean documentStart;
    private boolean okHandled = true;
    private long lastClick;
    private float x, y;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        enterImmersiveMode();

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        webView = new WebView(this);
        webView.setBackgroundColor(Color.BLACK);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        root.addView(webView, fill());
        cursor = new CursorView(this);
        int size = dp(28);
        root.addView(cursor, new FrameLayout.LayoutParams(size, size));
        cursor.setVisibility(View.GONE);
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setSupportZoom(false);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setGeolocationEnabled(false);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        if (Build.VERSION.SDK_INT >= 26) {
            webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true);
        }

        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);

        script = readScript();
        documentStart = WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT);
        if (documentStart) {
            // Also runs inside player iframes, including cross-origin ones.
            WebViewCompat.addDocumentStartJavaScript(webView, script, Collections.singleton("*"));
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                // Keep ad redirects from replacing the page; iframes are not affected.
                return request.isForMainFrame() && !isSite(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                if (!documentStart) view.evaluateJavascript(script, null);
            }

            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                // Low memory can kill the renderer; rebuild instead of crashing.
                root.removeView(view);
                view.destroy();
                webView = null;
                recreate();
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onShowCustomView(View view, CustomViewCallback callback) {
                if (customView != null) {
                    callback.onCustomViewHidden();
                    return;
                }
                customView = view;
                customViewCallback = callback;
                root.addView(view, root.indexOfChild(cursor), fill());
                webView.setVisibility(View.INVISIBLE);
                view.requestFocus();
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                enterImmersiveMode();
            }

            @Override
            public void onHideCustomView() {
                exitCustomView();
            }
        });

        Bundle restored = savedInstanceState != null ? savedInstanceState : readPersistedState();
        if (restored == null || webView.restoreState(restored) == null) {
            webView.loadUrl(HOME_URL);
        }
        webView.requestFocus();
    }

    private static boolean isSite(Uri url) {
        String host = url.getHost();
        if (!"https".equalsIgnoreCase(url.getScheme()) || host == null) return false;
        return host.equals("cinejoy.pk") || host.endsWith(".cinejoy.pk")
                || host.equals("cinejoy.to") || host.endsWith(".cinejoy.to");
    }

    private String readScript() {
        try (InputStream in = getAssets().open("tv.js")) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            throw new IllegalStateException("tv.js ontbreekt", e);
        }
    }

    // ---- Remote control ----

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (webView == null) return super.dispatchKeyEvent(event);
        int code = event.getKeyCode();
        boolean down = event.getAction() == KeyEvent.ACTION_DOWN;

        if (code == KeyEvent.KEYCODE_BACK) {
            if (!down && !event.isCanceled()) handleBack();
            return true;
        }
        if (code == KeyEvent.KEYCODE_MENU) {
            if (!down) togglePointer();
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            // Short press clicks on release; holding OK switches the pointer on or off.
            if (down && event.getRepeatCount() == 0) {
                okHandled = false;
            } else if (down && !okHandled
                    && event.getEventTime() - event.getDownTime() >= LONG_PRESS_MS) {
                okHandled = true;
                togglePointer();
            } else if (!down && !okHandled) {
                okHandled = true;
                click();
            }
            return true;
        }
        if (cursor.getVisibility() == View.VISIBLE && code >= KeyEvent.KEYCODE_DPAD_UP
                && code <= KeyEvent.KEYCODE_DPAD_RIGHT) {
            // Consumed here, so the player cannot seek or change audio track.
            if (down) movePointer(code, event.getRepeatCount());
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void click() {
        long now = SystemClock.uptimeMillis();
        if (now - lastClick < 300) return;
        lastClick = now;
        if (cursor.getVisibility() == View.VISIBLE) {
            sendTouch(MotionEvent.ACTION_DOWN, now);
            sendTouch(MotionEvent.ACTION_UP, now);
        } else {
            super.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            super.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
        }
    }

    private View content() {
        return customView != null ? customView : webView;
    }

    private void sendTouch(int action, long downTime) {
        long time = action == MotionEvent.ACTION_UP ? downTime + 50 : downTime;
        MotionEvent e = MotionEvent.obtain(downTime, time, action, x, y, 0);
        e.setSource(InputDevice.SOURCE_TOUCHSCREEN);
        content().dispatchTouchEvent(e);
        e.recycle();
    }

    private void togglePointer() {
        boolean on = cursor.getVisibility() != View.VISIBLE;
        cursor.setVisibility(on ? View.VISIBLE : View.GONE);
        if (on) {
            x = root.getWidth() / 2f;
            y = root.getHeight() / 2f;
            placeCursor();
        }
        Toast.makeText(this, on ? "Aanwijzer aan" : "Aanwijzer uit", Toast.LENGTH_SHORT).show();
    }

    private void movePointer(int code, int repeat) {
        float step = dp(Math.min(12 + repeat * 6, 56));
        float wantX = x, wantY = y;
        if (code == KeyEvent.KEYCODE_DPAD_LEFT) wantX -= step;
        if (code == KeyEvent.KEYCODE_DPAD_RIGHT) wantX += step;
        if (code == KeyEvent.KEYCODE_DPAD_UP) wantY -= step;
        if (code == KeyEvent.KEYCODE_DPAD_DOWN) wantY += step;
        x = Math.max(1, Math.min(root.getWidth() - 1, wantX));
        y = Math.max(1, Math.min(root.getHeight() - 1, wantY));
        placeCursor();
        // Pushing against an edge scrolls the page or list under the pointer.
        float v = wantY < y ? 1 : wantY > y ? -1 : 0;
        float h = wantX < x ? -1 : wantX > x ? 1 : 0;
        if (v != 0 || h != 0) sendMouse(MotionEvent.ACTION_SCROLL, h, v);
        else sendMouse(MotionEvent.ACTION_HOVER_MOVE, 0, 0);
    }

    private void placeCursor() {
        cursor.setTranslationX(x - dp(14));
        cursor.setTranslationY(y - dp(14));
    }

    private void sendMouse(int action, float h, float v) {
        MotionEvent.PointerProperties p = new MotionEvent.PointerProperties();
        p.toolType = MotionEvent.TOOL_TYPE_MOUSE;
        MotionEvent.PointerCoords c = new MotionEvent.PointerCoords();
        c.x = x;
        c.y = y;
        c.setAxisValue(MotionEvent.AXIS_HSCROLL, h);
        c.setAxisValue(MotionEvent.AXIS_VSCROLL, v);
        long now = SystemClock.uptimeMillis();
        MotionEvent e = MotionEvent.obtain(now, now, action, 1,
                new MotionEvent.PointerProperties[]{p}, new MotionEvent.PointerCoords[]{c},
                0, 0, 1, 1, 0, 0, InputDevice.SOURCE_MOUSE, 0);
        content().dispatchGenericMotionEvent(e);
        e.recycle();
    }

    private void handleBack() {
        if (cursor.getVisibility() == View.VISIBLE) {
            togglePointer();
        } else if (customView != null) {
            exitCustomView();
        } else {
            // First let the page close a menu or leave the player frame.
            webView.evaluateJavascript("!!(window.__tv && window.__tv.back())", handled -> {
                if ("true".equals(handled) || webView == null) return;
                if (webView.canGoBack()) webView.goBack();
                else Toast.makeText(this, "Je bent op de startpagina", Toast.LENGTH_SHORT).show();
            });
        }
    }

    // ---- Fullscreen and lifecycle ----

    private void exitCustomView() {
        if (customView == null) return;
        root.removeView(customView);
        customView = null;
        webView.setVisibility(View.VISIBLE);
        webView.requestFocus();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (customViewCallback != null) customViewCallback.onCustomViewHidden();
        customViewCallback = null;
        enterImmersiveMode();
    }

    private void enterImmersiveMode() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    private Bundle readPersistedState() {
        try (FileInputStream in = openFileInput(STATE_FILE)) {
            byte[] data = new byte[in.available()];
            int count = in.read(data);
            if (count <= 0) return null;
            Parcel parcel = Parcel.obtain();
            try {
                parcel.unmarshall(data, 0, count);
                parcel.setDataPosition(0);
                return parcel.readBundle(getClassLoader());
            } finally {
                parcel.recycle();
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private void persistState() {
        if (webView == null) return;
        Bundle state = new Bundle();
        if (webView.saveState(state) == null) return;
        Parcel parcel = Parcel.obtain();
        try {
            parcel.writeBundle(state);
            try (FileOutputStream out = openFileOutput(STATE_FILE, MODE_PRIVATE)) {
                out.write(parcel.marshall());
            }
        } catch (Exception ignored) {
            // Without saved state the app opens the homepage next time.
        } finally {
            parcel.recycle();
        }
    }

    @Override
    protected void onPause() {
        persistState();
        CookieManager.getInstance().flush();
        if (webView != null) {
            webView.onPause();
            webView.pauseTimers();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.resumeTimers();
            webView.onResume();
        }
        enterImmersiveMode();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) enterImmersiveMode();
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            exitCustomView();
            root.removeView(webView);
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private static FrameLayout.LayoutParams fill() {
        return new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    /** Flat dot, moved by translation: no animation, shadow or redraw of the page. */
    private static final class CursorView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CursorView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float r = getWidth() / 2f;
            paint.setColor(Color.BLACK);
            canvas.drawCircle(r, r, r, paint);
            paint.setColor(Color.rgb(149, 255, 80));
            canvas.drawCircle(r, r, r * 0.7f, paint);
            paint.setColor(Color.BLACK);
            canvas.drawCircle(r, r, r * 0.15f, paint);
        }
    }
}
