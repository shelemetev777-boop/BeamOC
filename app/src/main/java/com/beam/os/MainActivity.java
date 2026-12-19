package com.beam.os;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(3, 7, 16);
    private static final int PANEL = Color.rgb(13, 25, 43);
    private static final int PANEL_HI = Color.rgb(20, 57, 82);
    private static final int CYAN = Color.rgb(76, 205, 255);
    private static final int MUTED = Color.rgb(137, 158, 183);
    private LinearLayout root;
    private GridLayout grid;
    private TextView clock, date, count;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            Date now = new Date();
            if (clock != null) clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
            if (date != null) date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(now));
            handler.postDelayed(this, 30000);
        }
    };

    private static class AppEntry {
        String label, pkg;
        android.graphics.drawable.Drawable icon;
        AppEntry(String l, String p, android.graphics.drawable.Drawable i) { label=l; pkg=p; icon=i; }
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512);
        build();
        loadApps();
    }

    @Override protected void onResume() {
        super.onResume();
        handler.removeCallbacks(tick);
        handler.post(tick);
        loadApps();
    }

    @Override protected void onPause() {
        handler.removeCallbacks(tick);
        super.onPause();
    }

    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setIncludeFontPadding(false);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }

    private void build() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(42, 20, 42, 16);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(19, 47, 76), Color.rgb(6, 14, 29), BG}));
        setContentView(root);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(top, lp(-1, 62));
        TextView brand = text("BEAM", 27, Color.WHITE, true);
        top.addView(brand);
        TextView os = text("  /  OS", 17, CYAN, true);
        top.addView(os);
        View spacer = new View(this);
        top.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));
        LinearLayout timeBox = new LinearLayout(this);
        timeBox.setOrientation(LinearLayout.VERTICAL);
        timeBox.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        top.addView(timeBox);
        clock = text("--:--", 25, Color.WHITE, true);
        clock.setGravity(Gravity.RIGHT);
        timeBox.addView(clock);
        date = text("", 11, MUTED, false);
        date.setGravity(Gravity.RIGHT);
        timeBox.addView(date);
        TextView status = text("   ●  SYSTEM ONLINE", 11, CYAN, true);
        top.addView(status);

        LinearLayout hero = new LinearLayout(this);
        hero.setGravity(Gravity.CENTER_VERTICAL);
        hero.setPadding(26, 18, 26, 18);
        hero.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{Color.rgb(19, 51, 76), Color.rgb(14, 30, 49), Color.rgb(13, 24, 39)}));
        hero.setBackground(shape(Color.rgb(15, 34, 54), Color.rgb(40, 91, 124), 26));
        LinearLayout.LayoutParams heroLp = lp(-1, 126);
        heroLp.setMargins(0, 14, 0, 18);
        root.addView(hero, heroLp);
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        hero.addView(heroText, new LinearLayout.LayoutParams(0, -2, 1));
        heroText.addView(text("ENTER YOUR DIGITAL SPACE", 23, Color.WHITE, true));
        TextView subtitle = text("A deeper way to experience your Beam.", 14, Color.rgb(173, 207, 230), false);
        LinearLayout.LayoutParams subLp = lp(-1, 28);
        subLp.topMargin = 5;
        heroText.addView(subtitle, subLp);
        TextView mark = text("3D  /  SPACE", 13, CYAN, true);
        mark.setGravity(Gravity.CENTER);
        mark.setPadding(18, 10, 18, 10);
        mark.setBackground(shape(Color.rgb(10, 26, 42), Color.rgb(43, 115, 153), 18));
        hero.addView(mark, lp(-2, 44));

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(section, lp(-1, 40));
        TextView sectionTitle = text("YOUR WORLD", 13, CYAN, true);
        section.addView(sectionTitle);
        count = text("   DISCOVERING", 10, MUTED, true);
        section.addView(count);
        View sectionSpace = new View(this);
        section.addView(sectionSpace, new LinearLayout.LayoutParams(0, 1, 1));
        TextView refresh = text("↻  RESCAN APPS", 12, MUTED, true);
        refresh.setPadding(14, 8, 14, 8);
        refresh.setFocusable(true);
        refresh.setBackground(shape(PANEL, Color.rgb(43, 77, 103), 16));
        refresh.setOnFocusChangeListener((v, focused) ->
                v.setBackground(shape(focused ? PANEL_HI : PANEL, focused ? CYAN : Color.rgb(43, 77, 103), 16)));
        refresh.setOnClickListener(v -> loadApps());
        section.addView(refresh);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        scroll.setClipToPadding(false);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setUseDefaultMargins(false);
        scroll.addView(grid, new ScrollView.LayoutParams(-1, -2));

        LinearLayout footer = new LinearLayout(this);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(footer, lp(-1, 34));
        footer.addView(text("BEAM OS 1.2  •  SPATIAL UI", 10, MUTED, true));
        View footSpace = new View(this);
        footer.addView(footSpace, new LinearLayout.LayoutParams(0, 1, 1));
        TextView settings = text("⚙  ANDROID SETTINGS", 11, MUTED, true);
        settings.setFocusable(true);
        settings.setPadding(12, 4, 12, 4);
        settings.setBackground(shape(Color.TRANSPARENT, 0, 12));
        settings.setOnFocusChangeListener((v, focused) -> settings.setTextColor(focused ? CYAN : MUTED));
        settings.setOnClickListener(v -> openSettings());
        footer.addView(settings);
    }

    private void loadApps() {
        if (grid == null) return;
        grid.removeAllViews();
        PackageManager pm = getPackageManager();
        Intent query = new Intent(Intent.ACTION_MAIN, null);
        query.addCategory(Intent.CATEGORY_LAUNCHER);
        List<android.content.pm.ResolveInfo> found = pm.queryIntentActivities(query, 0);
        List<AppEntry> apps = new ArrayList<>();
        for (android.content.pm.ResolveInfo info : found) {
            String pkg = info.activityInfo.packageName;
            if (!pkg.equals(getPackageName()))
                apps.add(new AppEntry(info.loadLabel(pm).toString(), pkg, info.loadIcon(pm)));
        }
        Collections.sort(apps, (a, b) -> a.label.compareToIgnoreCase(b.label));
        if (count != null) count.setText("   " + apps.size() + " APPLICATIONS");
        if (apps.isEmpty()) {
            TextView empty = text("Приложения пока не найдены.", 16, MUTED, false);
            grid.addView(empty);
            return;
        }
        for (AppEntry app : apps) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER);
            card.setPadding(12, 12, 12, 10);
            card.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{Color.rgb(31, 58, 83), PANEL, Color.rgb(7, 15, 28)}));\n            card.setElevation(8f);\n            card.setTranslationZ(3f);\n            card.setCameraDistance(12000f);\n            card.setRotationX(1.5f);
            card.setFocusable(true);
            card.setClickable(true);
            card.setOnFocusChangeListener((v, focused) -> {
                v.animate().scaleX(focused ? 1.045f : 1f).scaleY(focused ? 1.045f : 1f).setDuration(130).start();
                v.setBackground(shape(focused ? PANEL_HI : PANEL,
                        focused ? CYAN : Color.rgb(31, 52, 74), 22));
            });
            card.setOnClickListener(v -> launch(app.pkg));
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(app.icon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconLp = lp(54, 54);
            iconLp.bottomMargin = 9;
            card.addView(icon, iconLp);
            TextView name = text(app.label, 13, Color.WHITE, true);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            card.addView(name, lp(-1, 38));
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = 124;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(6, 6, 6, 6);
            grid.addView(card, params);
        }
        if (grid.getChildCount() > 0) grid.getChildAt(0).requestFocus();
    }

    private void launch(String pkg) {
        Intent intent = getPackageManager().getLaunchIntentForPackage(pkg);
        if (intent != null) {
            try { startActivity(intent); } catch (Exception ignored) { }
        }
    }

    private void openSettings() {
        try { startActivity(new Intent("android.settings.SETTINGS")); } catch (Exception ignored) { }
    }

    @Override public boolean onKeyDown(int code, KeyEvent event) {
        if (code == KeyEvent.KEYCODE_MENU) { openSettings(); return true; }
        if (code == KeyEvent.KEYCODE_REFRESH) { loadApps(); return true; }
        return super.onKeyDown(code, event);
    }
}
