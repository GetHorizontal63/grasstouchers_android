package com.grasstouchers.ffl;

import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebView;
import androidx.activity.OnBackPressedCallback;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    // Back (the button or the edge swipe) goes back through the app's screens: it first lets the page close a
    // full-screen player (window.__gtBack), then steps back in the page history, and only leaves the app from the
    // first screen. Without this, Android closes the app on every back.
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The keyboard never covers a text field: the app sits between the system bars (edge-to-edge) and, while the
        // keyboard is open, ends at the keyboard's top edge. Capacitor's own edge-to-edge margins ignore the keyboard, so
        // this replaces them with the same margins plus the keyboard.
        WebView view = getBridge().getWebView();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            ViewGroup.MarginLayoutParams m = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            m.leftMargin = bars.left;
            m.topMargin = bars.top;
            m.rightMargin = bars.right;
            m.bottomMargin = Math.max(bars.bottom, ime.bottom);
            v.setLayoutParams(m);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(view);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView web = getBridge().getWebView();
                web.evaluateJavascript("(window.__gtBack && window.__gtBack()) || ''", result -> {
                    if (result != null && result.contains("handled")) return;
                    if (web.canGoBack()) {
                        web.goBack();
                    } else {
                        setEnabled(false);
                        getOnBackPressedDispatcher().onBackPressed();
                        setEnabled(true);
                    }
                });
            }
        });
    }
}
