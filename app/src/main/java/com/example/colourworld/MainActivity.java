package com.example.colourworld;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity implements TextToSpeech.OnInitListener {

    private static final String[][] COLOURS = {
            {"RED", "লাল", "#F44336", "#FFFFFF"},
            {"GREEN", "সবুজ", "#4CAF50", "#FFFFFF"},
            {"BLUE", "নীল", "#2196F3", "#FFFFFF"},
            {"YELLOW", "হলুদ", "#FFEB3B", "#212121"},
            {"ORANGE", "কমলা", "#FF9800", "#FFFFFF"},
            {"PINK", "গোলাপি", "#E91E63", "#FFFFFF"},
            {"PURPLE", "বেগুনি", "#9C27B0", "#FFFFFF"},
            {"BLACK", "কালো", "#212121", "#FFFFFF"},
            {"WHITE", "সাদা", "#FFFFFF", "#212121"},
            {"BROWN", "বাদামি", "#795548", "#FFFFFF"},
    };

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean bengaliOk = false;
    private FrameLayout root;
    private View menuView;
    private View fullView;

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        tts = new TextToSpeech(this, this);
        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#E8E8E8"));
        menuView = buildMenu();
        root.addView(menuView);
        setContentView(root);
    }

    @Override
    public void onInit(int status) {
        if (status != TextToSpeech.SUCCESS) return;
        ttsReady = true;
        Locale[] tries = {new Locale("bn", "BD"), new Locale("bn", "IN"), new Locale("bn")};
        for (Locale l : tries) {
            int r = tts.setLanguage(l);
            if (r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED) {
                bengaliOk = true;
                break;
            }
        }
    }

    private View buildMenu() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(16), dp(40), dp(16), dp(24));

        TextView t1 = text("My Colour World", 30, Color.parseColor("#212121"), true);
        TextView t2 = text("আমার রঙের জগৎ", 20, Color.parseColor("#444444"), false);
        t2.setPadding(0, dp(4), 0, dp(16));
        col.addView(t1);
        col.addView(t2);

        for (int i = 0; i < COLOURS.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(tile(COLOURS[i]), tileParams());
            row.addView(tile(COLOURS[i + 1]), tileParams());
            col.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        scroll.addView(col);
        return scroll;
    }

    private LinearLayout.LayoutParams tileParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(110), 1f);
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        return p;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        tv.setGravity(Gravity.CENTER);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        return tv;
    }

    private View tile(final String[] c) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(c[2]));
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(1), Color.parseColor("#BBBBBB"));
        box.setBackground(bg);
        int fg = Color.parseColor(c[3]);
        box.addView(text(c[0], 24, fg, true));
        TextView bn = text(c[1], 20, fg, true);
        bn.setPadding(0, dp(6), 0, 0);
        box.addView(bn);
        box.setOnClickListener(v -> showFull(c));
        return box;
    }

    private void showFull(String[] c) {
        FrameLayout f = new FrameLayout(this);
        f.setBackgroundColor(Color.parseColor(c[2]));
        int fg = Color.parseColor(c[3]);

        LinearLayout centre = new LinearLayout(this);
        centre.setOrientation(LinearLayout.VERTICAL);
        centre.setGravity(Gravity.CENTER);
        centre.addView(text(c[0], 56, fg, true));
        TextView bn = text(c[1], 48, fg, true);
        bn.setPadding(0, dp(16), 0, 0);
        centre.addView(bn);
        f.addView(centre, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        TextView hint = text("ফিরে যেতে স্ক্রিনে ট্যাপ করুন", 14, fg, false);
        FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM);
        hp.bottomMargin = dp(40);
        f.addView(hint, hp);

        f.setOnClickListener(v -> closeFull());
        fullView = f;
        root.addView(f);
        hideSystemBars(true);
        speak(c[1]);
    }

    private void closeFull() {
        if (fullView != null) {
            root.removeView(fullView);
            fullView = null;
        }
        if (tts != null) tts.stop();
        hideSystemBars(false);
    }

    private void speak(String bengaliName) {
        if (!ttsReady) {
            Toast.makeText(this, "টেক্সট-টু-স্পিচ চালু হয়নি", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!bengaliOk) {
            Toast.makeText(this, "বাংলা ভয়েস ইনস্টল নেই। Settings > Text-to-speech থেকে বাংলা ভয়েস ডাউনলোড করুন।",
                    Toast.LENGTH_LONG).show();
            try {
                Intent i = new Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA);
                startActivity(i);
            } catch (Exception ignored) { }
            return;
        }
        tts.speak(bengaliName, TextToSpeech.QUEUE_FLUSH, null, "colour");
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars(boolean hide) {
        View d = getWindow().getDecorView();
        d.setSystemUiVisibility(hide
                ? View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                  | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                : View.SYSTEM_UI_FLAG_VISIBLE);
    }

    @Override
    public void onBackPressed() {
        if (fullView != null) closeFull(); else super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
