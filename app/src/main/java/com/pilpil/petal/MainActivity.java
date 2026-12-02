package com.pilpil.petal;

import android.app.*;
import android.os.*;
import android.content.SharedPreferences;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.animation.ValueAnimator;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MainActivity extends Activity {
    private final int ink = Color.rgb(71, 52, 62), rose = Color.rgb(172, 74, 109), muted = Color.rgb(143, 120, 128);
    private final int cream = Color.rgb(255, 249, 245), pink = Color.rgb(250, 230, 236), green = Color.rgb(225, 238, 224);
    private SharedPreferences prefs;
    private Set<String> dates;
    private LinearLayout content;
    private FrameLayout root;
    private TextView clockText, action;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String screen = "today", renderedState = "";
    private final String[] defaults = {"15min oil massage", "a bouteille de grenadine", "a book of your choice", "A surprise date", "Breakfast in bed", "A sweet little adventure"};
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            String state = LocalDate.now() + ":" + (LocalTime.now().getHour() >= 19);
            if (!state.equals(renderedState)) render();
            updateClock();
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs = getSharedPreferences("petal", MODE_PRIVATE);
        dates = new HashSet<>(prefs.getStringSet("dates", Collections.emptySet()));
        if (saved != null) screen = saved.getString("screen", "today");
        getWindow().setStatusBarColor(cream);
        render();
    }
    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); out.putString("screen", screen); }
    @Override protected void onResume() { super.onResume(); handler.removeCallbacks(tick); tick.run(); }
    @Override protected void onPause() { handler.removeCallbacks(tick); super.onPause(); }
    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        t.setGravity(Gravity.CENTER_VERTICAL); t.setLineSpacing(dp(2), 1); return t;
    }
    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = text(value, size, color, bold); content.addView(t); return t;
    }
    private void gap(int amount) { content.addView(new View(this), new LinearLayout.LayoutParams(1, dp(amount))); }
    private LinearLayout vertical() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout card(int color) {
        LinearLayout l = vertical(); l.setPadding(dp(20), dp(20), dp(20), dp(20)); l.setBackground(bg(color, 26));
        content.addView(l, new LinearLayout.LayoutParams(-1, -2)); return l;
    }
    private TextView button(String title, Runnable click) {
        TextView b = text(title, 16, Color.WHITE, true); b.setGravity(Gravity.CENTER); b.setPadding(dp(16), dp(16), dp(16), dp(16));
        b.setMinHeight(dp(54)); b.setBackground(bg(rose, 18)); b.setOnClickListener(v -> click.run());
        b.setFocusable(true); b.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info); info.setClassName("android.widget.Button");
            }
        });
        return b;
    }
    private void render() {
        renderedState = LocalDate.now() + ":" + (LocalTime.now().getHour() >= 19);
        clockText = null; action = null;
        root = new FrameLayout(this); root.setBackgroundColor(cream);
        LinearLayout shell = vertical(); root.addView(shell, new FrameLayout.LayoutParams(-1, -1));
        shell.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(), insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setClipToPadding(false);
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        content = vertical(); content.setPadding(dp(24), dp(22), dp(24), dp(24)); scroll.addView(content);
        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this); logo.setImageResource(R.drawable.ic_petal);
        logo.setContentDescription("Floflo's cat with an F");
        LinearLayout.LayoutParams logoSize = new LinearLayout.LayoutParams(dp(42), dp(42)); logoSize.setMarginEnd(dp(8));
        header.addView(logo, logoSize);
        TextView brand = text("paws", 27, rose, true); header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        if (dates.contains(LocalDate.now().toString())) {
            ImageButton undo = new ImageButton(this);
            undo.setImageResource(R.drawable.ic_red_paw);
            undo.setPadding(dp(12), dp(12), dp(12), dp(12));
            undo.setBackground(bg(pink, 24));
            undo.setContentDescription("Today's pill is logged. Undo mistaken check-in");
            undo.setOnClickListener(v -> confirmUndo());
            header.addView(undo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        }
        TextView settings = text("Prizes  ♡", 14, rose, true); settings.setPadding(dp(12), dp(12), dp(12), dp(12));
        settings.setContentDescription("Customize reward prizes"); settings.setOnClickListener(v -> editPrizes()); settings.setFocusable(true);
        header.addView(settings); content.addView(header); gap(24);
        if (screen.equals("today")) today(); else journey();
        LinearLayout nav = new LinearLayout(this); nav.setPadding(dp(24), dp(10), dp(24), dp(12)); nav.setBackgroundColor(cream);
        for (String page : new String[]{"today", "journey"}) {
            TextView tab = text(page.equals("today") ? "🐾  Today" : "♡  My paw trail", 15, page.equals(screen) ? rose : muted, true);
            tab.setGravity(Gravity.CENTER); tab.setPadding(dp(8), dp(15), dp(8), dp(15));
            tab.setBackground(bg(page.equals(screen) ? pink : cream, 18)); tab.setSelected(page.equals(screen)); tab.setFocusable(true);
            tab.setOnClickListener(v -> { screen = page; render(); }); nav.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
        }
        shell.addView(nav); setContentView(root); shell.requestApplyInsets(); updateClock();
    }
    private void bar(LinearLayout parent, int current, int max) {
        ProgressBar p = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        p.setMax(max); p.setProgress(current); p.setProgressTintList(android.content.res.ColorStateList.valueOf(rose));
        p.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(235, 211, 218)));
        p.setContentDescription(current + " of " + max + " days completed");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, dp(12)); lp.topMargin = dp(12); lp.bottomMargin = dp(12); parent.addView(p, lp);
    }
    private void today() {
        LocalDate now = LocalDate.now(); int week = Progress.weekCount(now, dates);
        label(now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())).toUpperCase(Locale.getDefault()), 12, muted, true); gap(6);
        label("Little paws for Floflo.", 28, ink, true); gap(8);
        label("A little moment just for you, Floflo. ♡", 15, muted, false); gap(24);
        LinearLayout weekly = card(Color.WHITE);
        weekly.addView(text("THIS WEEK                         " + week + " / 7", 12, rose, true)); bar(weekly, week, 7);
        LinearLayout days = new LinearLayout(this);
        LocalDate monday = Progress.monday(now);
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i); boolean done = dates.contains(day.toString());
            LinearLayout col = vertical(); col.setGravity(Gravity.CENTER);
            TextView name = text(day.format(DateTimeFormatter.ofPattern("EEEEE", Locale.getDefault())), 12, muted, false); name.setGravity(Gravity.CENTER); col.addView(name);
            TextView dot = text(done ? "🐾" : String.valueOf(day.getDayOfMonth()), done ? 23 : 14, done ? rose : muted, day.equals(now));
            dot.setGravity(Gravity.CENTER); dot.setBackground(bg(done ? pink : day.equals(now) ? green : cream, 30));
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(32), dp(38)); dotLp.topMargin = dp(8); col.addView(dot, dotLp);
            col.setContentDescription(day + (done ? ", pill logged" : ", not logged")); days.addView(col, new LinearLayout.LayoutParams(0, -2, 1));
        }
        weekly.addView(days); gap(18);
        boolean done = dates.contains(now.toString()), open = Progress.canCheckIn(LocalDateTime.now(), dates);
        LinearLayout hero = card(pink); hero.setGravity(Gravity.CENTER_HORIZONTAL);
        CatView cat = new CatView(); hero.addView(cat, new LinearLayout.LayoutParams(-1, dp(155)));
        TextView title = text(done ? "Purr-fect, Floflo!" : open ? "It’s your moment, Floflo" : "A paw awaits, Floflo", 23, ink, true); title.setGravity(Gravity.CENTER); hero.addView(title);
        TextView description = text(done ? "Proud of you, Floflo. One little paw at a time. ♡" : open ? "Taken your pill, Floflo? Save today's paw." : "Your evening check-in opens at 7 pm.", 14, muted, false);
        description.setGravity(Gravity.CENTER); description.setPadding(0, dp(8), 0, dp(12)); hero.addView(description);
        clockText = text("", 30, rose, true); clockText.setGravity(Gravity.CENTER); clockText.setTypeface(Typeface.MONOSPACE, Typeface.BOLD); hero.addView(clockText);
        action = button(done ? "✓  Today's paw is saved" : open ? "I've taken my pill  ♡" : "See you at 7 pm  ♡", this::checkIn);
        action.setEnabled(open); action.setAlpha(open ? 1f : .55f);
        LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(-1, -2); b.topMargin = dp(16); hero.addView(action, b);
        gap(18); nextReward(); gap(18);
        TextView note = label("Made with love for Floflo. Every little paw counts.\nCheck-ins open 7 pm–midnight, in your local time.", 12, muted, false); note.setGravity(Gravity.CENTER);
    }
    private void updateClock() {
        if (clockText == null) return;
        LocalDateTime now = LocalDateTime.now();
        if (dates.contains(now.toLocalDate().toString())) { clockText.setText("♡ +1 paw"); clockText.setTextSize(20); }
        else if (now.getHour() >= 19) { clockText.setText("Until midnight"); clockText.setTextSize(16); }
        else {
            long s = Progress.secondsUntilEvening(now);
            clockText.setText(String.format(Locale.getDefault(), "%02d : %02d : %02d", s / 3600, (s % 3600) / 60, s % 60));
        }
    }
    private String prize(int index) { return prefs.getString("prize_" + index, index < defaults.length ? defaults[index] : "A surprise just for you"); }
    private void nextReward() {
        int progress = dates.size() % 7, index = dates.size() / 7;
        LinearLayout reward = card(green);
        reward.addView(text("FLOFLO’S NEXT LITTLE TREAT", 11, muted, true));
        reward.addView(text("🎁  " + prize(index), 20, ink, true));
        bar(reward, progress, 7);
        reward.addView(text((7 - progress) + (progress == 6 ? " more paw" : " more paws") + " to unwrap it", 13, muted, false));
    }
    private void journey() {
        label("FLOFLO’S HAPPY LITTLE HISTORY", 12, muted, true); gap(6);
        label("One paw at a time.", 28, ink, true); gap(8);
        label("Look at your lovely paw trail, Floflo. ♡", 15, muted, false); gap(22);
        LinearLayout stats = card(pink);
        stats.addView(text(dates.size() + (dates.size() == 1 ? " paw" : " paws") + "  ·  " + (dates.size() / 7) + (dates.size() / 7 == 1 ? " treat" : " treats"), 25, rose, true));
        stats.addView(text("Each little paw counts, Floflo.", 14, muted, false)); gap(18); nextReward(); gap(24);
        label("The treat trail", 21, ink, true); gap(12);
        int unlocked = dates.size() / 7;
        for (int i = 0; i < unlocked + 3; i++) {
            final int index = i; boolean earned = i < unlocked, next = i == unlocked;
            LinearLayout row = card(earned ? green : Color.WHITE);
            if (!earned && !next) {
                LinearLayout title = new LinearLayout(this); title.setGravity(Gravity.CENTER_VERTICAL);
                title.addView(new ChestView(), new LinearLayout.LayoutParams(dp(38), dp(32)));
                title.addView(text("  Mystery chest", 18, ink, true)); row.addView(title);
            } else row.addView(text(earned ? "🐾  " + prize(i) : "🎁  " + prize(i), 18, ink, true));
            row.addView(text("Paw " + ((i + 1) * 7) + (earned ? "  ·  Unlocked with love" : next ? "  ·  Up next" : "  ·  A surprise for later"), 13, muted, false));
            if (earned) {
                boolean claimed = prefs.getBoolean("claimed_" + i, false);
                TextView claim = button(claimed ? "✓  Treat enjoyed" : "Mark treat as enjoyed", () -> {
                    prefs.edit().putBoolean("claimed_" + index, true).apply(); render();
                }); claim.setEnabled(!claimed); claim.setAlpha(claimed ? .55f : 1f);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.topMargin = dp(12); row.addView(claim, lp);
            }
            gap(10);
        }
        gap(14); label("Your paws", 21, ink, true); gap(12);
        if (dates.isEmpty()) label("Your first little paw is waiting, Floflo. See you this evening! ♡", 15, muted, false);
        else {
            ArrayList<String> sorted = new ArrayList<>(dates); sorted.sort(Collections.reverseOrder());
            for (String date : sorted) {
                TextView entry = label("🐾   " + LocalDate.parse(date).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault())), 15, rose, false);
                entry.setPadding(0, dp(8), 0, dp(8));
            }
        }
    }
    private void checkIn() {
        LocalDateTime now = LocalDateTime.now();
        if (!Progress.canCheckIn(now, dates)) { render(); return; }
        Set<String> updated = new HashSet<>(dates); updated.add(now.toLocalDate().toString());
        // Persist before celebrating, so a failed write cannot appear to save a dose.
        if (!prefs.edit().putStringSet("dates", updated).commit()) {
            Toast.makeText(this, "Couldn't save your paw. Please try again.", Toast.LENGTH_LONG).show(); return;
        }
        dates = updated; render();
        root.performHapticFeedback(Build.VERSION.SDK_INT >= 30 ? HapticFeedbackConstants.CONFIRM : HapticFeedbackConstants.VIRTUAL_KEY);
        Confetti confetti = new Confetti(); root.addView(confetti, new FrameLayout.LayoutParams(-1, -1)); confetti.start();
        if (dates.size() % 7 == 0) new AlertDialog.Builder(this).setTitle("A little treat for Floflo! 🎁")
            .setMessage("Well done, Floflo! Seven more paws! You've unlocked:\n\n" + prize(dates.size() / 7 - 1)).setPositiveButton("Lovely!", null).show();
    }
    private void confirmUndo() {
        // Capture the date so a confirmation spanning midnight never removes a different day.
        LocalDate loggedDate = LocalDate.now();
        if (!dates.contains(loggedDate.toString())) { render(); return; }
        new AlertDialog.Builder(this).setTitle("Undo this paw, Floflo?")
            .setMessage("Tapped by mistake? Remove your pill check-in for "
                + loggedDate.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()))
                + "? Your paw count and reward progress will be updated.")
            .setNegativeButton("Keep it", null)
            .setPositiveButton("Undo check-in", (dialog, which) -> undoCheckIn(loggedDate))
            .show();
    }
    private void undoCheckIn(LocalDate loggedDate) {
        Set<String> updated = new HashSet<>(dates);
        if (!updated.remove(loggedDate.toString())) return;
        SharedPreferences.Editor edit = prefs.edit().putStringSet("dates", updated);
        // A reward that becomes locked again must not retain an accidental claim.
        for (int i = updated.size() / 7; i < dates.size() / 7; i++) edit.remove("claimed_" + i);
        if (!edit.commit()) {
            Toast.makeText(this, "Couldn't undo your paw. Please try again.", Toast.LENGTH_LONG).show(); return;
        }
        dates = updated;
        render();
        Toast.makeText(this, "Check-in removed, Floflo. ♡", Toast.LENGTH_SHORT).show();
    }
    private void editPrizes() {
        int first = dates.size() / 7;
        String[] items = new String[6];
        for (int i = 0; i < items.length; i++) items[i] = "Treat " + (first + i + 1) + " · " + (i == 0 ? prize(first) : "Mystery chest");
        new AlertDialog.Builder(this).setTitle("Customize upcoming treats")
            .setItems(items, (dialog, which) -> {
                int index = first + which;
                EditText input = new EditText(this); input.setSingleLine(true); input.setText(prize(index)); input.setSelectAllOnFocus(true);
                input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(80)});
                LinearLayout box = vertical(); box.setPadding(dp(24), dp(8), dp(24), 0); box.addView(input);
                AlertDialog edit = new AlertDialog.Builder(this).setTitle("Treat " + (index + 1)).setView(box)
                    .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create();
                edit.setOnShowListener(d -> edit.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String value = input.getText().toString().trim();
                    if (value.isEmpty()) { input.setError("Give this treat a name"); return; }
                    prefs.edit().putString("prize_" + index, value).apply(); edit.dismiss(); render();
                })); edit.show();
            }).setNegativeButton("Done", null).show();
    }
    private class ChestView extends View {
        private final Paint p = new Paint(3);
        ChestView() { super(MainActivity.this); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
        @Override protected void onDraw(Canvas c) {
            c.save(); c.scale(getWidth() / 38f, getHeight() / 32f);
            p.setColor(0xFFBD7893); c.drawRoundRect(2, 4, 36, 29, 5, 5, p);
            p.setColor(0xFF95536E); c.drawRect(2, 14, 36, 17, p);
            p.setColor(0xFFF4D28D); c.drawRect(7, 4, 11, 29, p); c.drawRect(27, 4, 31, 29, p);
            c.drawRoundRect(15, 12, 23, 21, 2, 2, p);
            p.setColor(ink); c.drawCircle(19, 16, 1.5f, p); c.drawRect(18.5f, 16, 19.5f, 19, p);
            c.restore();
        }
    }
    private class CatView extends View {
        private final Paint p = new Paint(3);
        CatView() { super(MainActivity.this); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c); c.save(); c.translate(getWidth() / 2f, dp(77)); c.scale(dp(1), dp(1));
            // A curled tail, little loaf body, and soft triangular ears.
            p.setColor(0xFFD98BA7); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(12); p.setStrokeCap(Paint.Cap.ROUND);
            c.drawArc(19, 17, 72, 58, -75, 265, false, p); p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFE9B3C4); c.drawOval(-37, 3, 37, 64, p);
            Path ears = new Path(); ears.moveTo(-39, -17); ears.lineTo(-38, -59); ears.lineTo(-10, -38);
            ears.moveTo(10, -38); ears.lineTo(38, -59); ears.lineTo(39, -17); ears.close(); c.drawPath(ears, p);
            c.drawOval(-43, -43, 43, 30, p);
            p.setColor(0xFFCE7C9A);
            Path inner = new Path(); inner.moveTo(-33, -29); inner.lineTo(-32, -48); inner.lineTo(-18, -37); inner.close();
            inner.moveTo(18, -37); inner.lineTo(32, -48); inner.lineTo(33, -29); inner.close(); c.drawPath(inner, p);
            p.setColor(0xFFFFEEE7); c.drawOval(-23, 24, 23, 59, p);
            c.drawOval(-31, 49, -5, 65, p); c.drawOval(5, 49, 31, 65, p);
            p.setColor(ink); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f);
            c.drawArc(-25, -13, -9, -1, 190, 160, false, p); c.drawArc(9, -13, 25, -1, 190, 160, false, p);
            c.drawArc(-10, 0, 0, 12, 0, 160, false, p); c.drawArc(0, 0, 10, 12, 20, 160, false, p);
            c.drawLine(-30, 0, -49, -4, p); c.drawLine(-30, 6, -48, 9, p);
            c.drawLine(30, 0, 49, -4, p); c.drawLine(30, 6, 48, 9, p); p.setStyle(Paint.Style.FILL);
            p.setColor(rose); Path nose = new Path(); nose.moveTo(-4, -2); nose.lineTo(4, -2); nose.lineTo(0, 3); nose.close(); c.drawPath(nose, p);
            p.setColor(0xFFDD91A6); c.drawOval(-28, 4, -16, 11, p); c.drawOval(16, 4, 28, 11, p);
            p.setColor(rose); p.setTextSize(18); c.drawText("♡", -78, -30, p);
            drawPaw(c, 70, -28, 0.7f); drawPaw(c, -65, 36, 0.5f); c.restore();
        }
        private void drawPaw(Canvas c, float x, float y, float scale) {
            c.save(); c.translate(x, y); c.scale(scale, scale); p.setColor(rose);
            c.drawOval(-10, -1, 10, 13, p);
            c.drawOval(-16, -12, -9, -2, p); c.drawOval(-8, -18, -1, -6, p);
            c.drawOval(1, -18, 8, -6, p); c.drawOval(9, -12, 16, -2, p); c.restore();
        }
    }
    private class Confetti extends View {
        private final Paint p = new Paint(3);
        private final float[] xs = new float[75], speeds = new float[75], angles = new float[75];
        private final int[] colors = {0xFFD98BA7, 0xFFEAC46C, 0xFF9BB78E, 0xFFC5AFE0};
        private float fraction;
        private ValueAnimator animator;
        Confetti() {
            super(MainActivity.this); setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            Random random = new Random();
            for (int i = 0; i < xs.length; i++) { xs[i] = random.nextFloat(); speeds[i] = .6f + random.nextFloat() * .8f; angles[i] = random.nextFloat() * 360; }
        }
        void start() {
            animator = ValueAnimator.ofFloat(0, 1); animator.setDuration(2200);
            animator.addUpdateListener(a -> { fraction = (float) a.getAnimatedValue(); invalidate(); });
            animator.addListener(new android.animation.AnimatorListenerAdapter() {
                @Override public void onAnimationEnd(android.animation.Animator a) { if (getParent() instanceof FrameLayout) ((FrameLayout)getParent()).removeView(Confetti.this); }
            }); animator.start();
        }
        @Override protected void onDetachedFromWindow() { if (animator != null) { animator.removeAllListeners(); animator.cancel(); } super.onDetachedFromWindow(); }
        @Override protected void onDraw(Canvas c) {
            for (int i = 0; i < xs.length; i++) {
                p.setColor(colors[i % colors.length]); p.setAlpha((int)(255 * (1 - fraction)));
                c.save(); c.translate(xs[i] * getWidth() + (float)Math.sin(fraction * 9 + i) * dp(24), -dp(30) + fraction * (getHeight() + dp(100)) * speeds[i]);
                c.rotate(angles[i] + fraction * 400); c.drawRoundRect(0, 0, dp(7), dp(13), dp(2), dp(2), p); c.restore();
            }
        }
    }
}
