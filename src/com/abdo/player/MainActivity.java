/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-channel-player-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdo.player;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    /** Ownership marker: ABDO-OWN-channel-player-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-channel-player-2026";

    static final int BG = 0xFF11161C, BG2 = 0xFF131B22, PUR = 0xFF13AB9C, PUR_D = 0xFF0F8378,
        TXT = 0xFFF2FBFA, MUT = 0xFFA6C4C4, GREY = 0xFF5E7A7C, GRN = 0xFF43C98A, CARD = 0xFF1A232C, PUR_L2 = 0xFF49D7C6;

    static final int REQ_OPEN = 41;

    FrameLayout root;
    Chan.File file;
    String fileName = "";
    IptvIndex index;
    RadioIndex radioIndex;
    boolean indexLoading;
    boolean listVisible;
    static final long WEEK = 7L * 24 * 60 * 60 * 1000;
    int matched, total;
    boolean radioTab;
    String query = "", satFilter = "", favFilter = "";
    List<Chan> shown = new ArrayList<>();
    ListAdapter2 adapter;
    TextView stats;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Window w = getWindow();
        w.setStatusBarColor(0xFF0C4A45); w.setNavigationBarColor(BG);
        root = new FrameLayout(this);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG2, 0xFF122329, 0xFF111B22, BG}));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(0, insets.getSystemWindowInsetTop(), 0, insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(root);
        showOpen();
        autoRefreshIndex();
    }

    /** Silent refresh: on app open only, when the cache is missing or older than a week. No background service. */
    void autoRefreshIndex() {
        if (indexLoading) return;
        java.io.File f = IptvIndex.cacheFile(this);
        java.io.File rf = RadioIndex.cacheFile(this);
        boolean iptvOld = !f.exists() || System.currentTimeMillis() - f.lastModified() >= WEEK || !IptvIndex.cached(this);
        boolean radioOld = !rf.exists() || System.currentTimeMillis() - rf.lastModified() >= WEEK || !RadioIndex.cached(this);
        if (!iptvOld && !radioOld) return;
        indexLoading = true;
        new Thread(() -> {
            if (iptvOld) { try { IptvIndex.download(this); index = null; } catch (Exception ignore) {} }
            if (radioOld) { try { RadioIndex.download(this); radioIndex = null; } catch (Exception ignore) {} }
            matchAll();
            indexLoading = false;
            runOnUiThread(() -> { if (listVisible && adapter != null) refilter(); });
        }).start();
    }

    // ---------- shared widgets ----------

    GradientDrawable card(int color, float r) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color); g.setCornerRadius(r);
        g.setStroke(2, 0x33FFFFFF);
        return g;
    }

    GradientDrawable glass(int c1, int c2, float r) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(r); g.setStroke(2, 0x4D49D7C6);
        return g;
    }

    TextView tv(String s, float sp, int color, int style) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setTypeface(Typeface.DEFAULT, style);
        return t;
    }

    Button btn(String s, boolean primary) {
        Button b = new Button(this);
        b.setText(s); b.setTextSize(16); b.setAllCaps(false);
        b.setTextColor(primary ? Color.WHITE : TXT);
        b.setBackground(primary ? glass(PUR, PUR_D, 40) : glass(0xFF1A232C, 0xFF151D25, 40));
        b.setMinHeight(0); b.setMinimumHeight(0);
        b.setPadding(28, 18, 28, 18);
        return b;
    }

    // ---------- open screen ----------

    void showOpen() {
        // Full-height home: teal glass gradient fills the screen, content vertically centered.
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setPadding(40, 30, 40, 40);
        col.setBackgroundColor(Color.TRANSPARENT);
        Space top = new Space(this);
        col.addView(top, new LinearLayout.LayoutParams(1, 0, 0.9f));

        ImageView logo = new ImageView(this);
        logo.setImageDrawable(getResources().getDrawable(getResources().getIdentifier("ic_launcher", "mipmap", getPackageName()), null));
        int lp = (int)(110 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams ll = new LinearLayout.LayoutParams(lp, lp);
        ll.setMargins(0, 0, 0, 26);
        col.addView(logo, ll);

        TextView title = tv("مشغل القنوات", 40, TXT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        col.addView(title);
        TextView sub = tv("شغّل قنوات ملف الريسيفر بدون طبق", 18, MUT, 0);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 14, 0, 60);
        col.addView(sub);

        Button open = btn("فتح ملف قنوات", true);
        open.setTextSize(22);
        open.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            startActivityForResult(i, REQ_OPEN);
        });
        col.addView(open, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(glass(0xFF1A232C, 0xFF141D25, 30));
        card.setPadding(36, 34, 36, 34);
        TextView body = tv("التطبيق اصدار تجريبي وتم تطويره كثيرا لاكن بلا جدوي\nمعظم القنوات تحتاج إلي ارسال وتردد ومستقبل عدسة LNB فعليا\nويصعب علينا حصر موديلات و سوفت وير جميع الأجهزة\nنسخه لتجربة الملف فقط الناتج عن برنامج محرر القنوات", 17, MUT, 0);
        body.setLineSpacing(8, 1.15f);
        card.addView(body);
        TextView dua = tv("صدقة جارية عن والدايٍ الرجاء الدعاء 🤲", 19, TXT, Typeface.BOLD);
        dua.setGravity(Gravity.CENTER);
        dua.setPadding(0, 30, 0, 8);
        card.addView(dua);
        TextView sig = tv("عـــبـــدالـــرحـــمـــن", 21, PUR_L2, Typeface.BOLD);
        sig.setGravity(Gravity.CENTER);
        card.addView(sig);
        LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cl.setMargins(0, 48, 0, 0);
        col.addView(card, cl);
        Space bottom = new Space(this);
        col.addView(bottom, new LinearLayout.LayoutParams(1, 0, 1.3f));

        root.removeAllViews();
        root.addView(col, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        listVisible = false;
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        if (req == REQ_OPEN && res == RESULT_OK && data != null) {
            try {
                Uri u = data.getData();
                fileName = lastSeg(u);
                InputStream in = getContentResolver().openInputStream(u);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[65536]; int r;
                while ((r = in.read(buf)) != -1) bos.write(buf, 0, r);
                in.close();
                file = Chan.open(bos.toByteArray());
                matchAll();
                showList();
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage() != null ? e.getMessage() : "تعذر فتح الملف", Toast.LENGTH_LONG).show();
            }
        }
    }

    String lastSeg(Uri u) {
        String p = u.getLastPathSegment();
        if (p == null) return "file";
        int i = p.lastIndexOf('/');
        return i >= 0 ? p.substring(i + 1) : p;
    }

    void matchAll() {
        if (file == null) return;
        total = file.tv.size() + file.radio.size();
        matched = 0;
        try {
            if (index == null && IptvIndex.cached(this)) index = IptvIndex.load(this);
            if (radioIndex == null && RadioIndex.cached(this)) radioIndex = RadioIndex.load(this);
        } catch (Exception e) { /* keep what loaded */ }
        for (Chan c : file.tv) {
            List<Chan.Src> ss = new ArrayList<>();
            if (index != null && !c.name.isEmpty())
                for (IptvIndex.E e : index.bestAll(c.name)) ss.add(new Chan.Src(e.url, e.name, e.ua, e.ref, e.src));
            c.setSrcs(ss);
        }
        for (Chan c : file.radio) {
            List<Chan.Src> ss = new ArrayList<>();
            if (radioIndex != null && !c.name.isEmpty())
                for (RadioIndex.S r : radioIndex.bestAll(c.name)) ss.add(new Chan.Src(r.url, r.name, null, null, "radio"));
            if (index != null && !c.name.isEmpty())
                for (IptvIndex.E e : index.bestAll(c.name)) ss.add(new Chan.Src(e.url, e.name, e.ua, e.ref, e.src));
            if (ss.size() > 6) ss = ss.subList(0, 6);
            c.setSrcs(ss);
        }
        for (Chan c : file.tv) if (c.streamUrl != null) matched++;
        for (Chan c : file.radio) if (c.streamUrl != null) matched++;
    }

    // ---------- list screen ----------

    void showList() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{BG, 0xFF111B22}));

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(24, 18, 24, 10);
        Button back = btn("رجوع", false);
        back.setTextSize(13); back.setPadding(20, 10, 20, 10);
        back.setOnClickListener(v -> { file = null; showOpen(); });
        bar.addView(back);
        stats = tv("", 13, MUT, 0);
        stats.setGravity(Gravity.CENTER);
        bar.addView(stats, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        col.addView(bar);

        EditText search = new EditText(this);
        search.setHint("بحث عن قناة"); search.setTextSize(15);
        search.setTextColor(TXT); search.setHintTextColor(GREY);
        search.setBackground(card(CARD, 24));
        search.setPadding(28, 8, 28, 8);
        LinearLayout.LayoutParams sl = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sl.setMargins(24, 4, 24, 10);
        col.addView(search, sl);

        LinearLayout filters = new LinearLayout(this);
        filters.setPadding(24, 0, 24, 8);
        Button bSat = btn("القمر: الكل", false);
        Button bFav = btn("المفضلة: الكل", false);
        Button bBand = btn(radioTab ? "إذاعة" : "تلفزيون", false);
        for (Button b : new Button[]{bSat, bFav, bBand}) { b.setTextSize(12); b.setPadding(14, 8, 14, 8); }
        LinearLayout.LayoutParams fl = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        fl.setMargins(4, 0, 4, 0);
        filters.addView(bSat, fl); filters.addView(bFav, new LinearLayout.LayoutParams(fl)); filters.addView(bBand, new LinearLayout.LayoutParams(fl));
        col.addView(filters);

        ListView lv = new ListView(this);
        lv.setDivider(null); lv.setDividerHeight(12);
        lv.setPadding(20, 4, 20, 20);
        lv.setClipToPadding(false);
        adapter = new ListAdapter2();
        lv.setAdapter(adapter);
        lv.setOnItemClickListener((p, v, pos, id) -> play(pos));
        col.addView(lv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        search.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { query = s.toString().trim(); refilter(); }
            public void afterTextChanged(android.text.Editable s) {}
        });
        bSat.setOnClickListener(v -> {
            List<String> sats = new ArrayList<>(); sats.add("");
            for (Chan c : band()) if (!c.sat.isEmpty() && !sats.contains(c.sat)) sats.add(c.sat);
            String[] items = new String[sats.size()];
            for (int i = 0; i < sats.size(); i++) items[i] = sats.get(i).isEmpty() ? "كل الأقمار" : sats.get(i);
            glassDialog("القمر", items, w -> { satFilter = sats.get(w); bSat.setText("القمر: " + (satFilter.isEmpty() ? "الكل" : satFilter)); refilter(); });
        });
        bFav.setOnClickListener(v -> {
            List<String> favs = new ArrayList<>(); favs.add("");
            for (Chan c : band()) if (!c.fav.isEmpty() && !favs.contains(c.fav)) favs.add(c.fav);
            String[] items = new String[favs.size()];
            for (int i = 0; i < favs.size(); i++) items[i] = favs.get(i).isEmpty() ? "كل المفضلات" : favs.get(i);
            glassDialog("المفضلة", items, w -> { favFilter = favs.get(w); bFav.setText("المفضلة: " + (favFilter.isEmpty() ? "الكل" : favFilter)); refilter(); });
        });
        bBand.setOnClickListener(v -> { radioTab = !radioTab; bBand.setText(radioTab ? "إذاعة" : "تلفزيون"); refilter(); });

        root.removeAllViews();
        root.addView(col);
        listVisible = true;
        refilter();
    }

    List<Chan> band() { return radioTab ? file.radio : file.tv; }

    void refilter() {
        shown.clear();
        String q = Match.normAr(query).isEmpty() ? Match.normEn(query) : Match.normAr(query);
        for (Chan c : band()) {
            if (!satFilter.isEmpty() && !satFilter.equals(c.sat)) continue;
            if (!favFilter.isEmpty() && !favFilter.equals(c.fav)) continue;
            if (!q.isEmpty()) {
                String n1 = Match.normAr(c.name), n2 = Match.normEn(c.name);
                if (!n1.contains(q) && !n2.contains(q)) continue;
            }
            shown.add(c);
        }
        int m = 0; for (Chan c : band()) if (c.streamUrl != null) m++;
        stats.setText(fileName + " (" + file.type + ") • تعمل " + m + " من " + band().size());
        adapter.notifyDataSetChanged();
    }

    class ListAdapter2 extends BaseAdapter {
        public int getCount() { return shown.size(); }
        public Object getItem(int i) { return shown.get(i); }
        public long getItemId(int i) { return i; }
        public View getView(int i, View v, ViewGroup p) {
            Chan c = shown.get(i);
            LinearLayout row = new LinearLayout(MainActivity.this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(24, 14, 24, 14);
            row.setBackground(glass(0xFF1A232C, 0xFF141C24, 22));
            TextView num = tv(String.valueOf(c.num), 14, c.streamUrl != null ? PUR : GREY, Typeface.BOLD);
            num.setMinWidth(80); num.setGravity(Gravity.CENTER);
            row.addView(num);
            LinearLayout mid = new LinearLayout(MainActivity.this);
            mid.setOrientation(LinearLayout.VERTICAL);
            TextView nm = tv(c.name.isEmpty() ? "(بدون اسم)" : c.name, 16, c.streamUrl != null ? TXT : GREY, Typeface.NORMAL);
            mid.addView(nm);
            StringBuilder info = new StringBuilder();
            if (!c.sat.isEmpty()) info.append(c.sat);
            if (!c.fav.isEmpty()) { if (info.length() > 0) info.append(" • "); info.append(c.fav); }
            if (c.hd) { if (info.length() > 0) info.append(" • "); info.append("HD"); }
            if (c.scr) { if (info.length() > 0) info.append(" • "); info.append("مشفرة"); }
            if (info.length() > 0) { TextView inf = tv(info.toString(), 12, c.streamUrl != null ? MUT : GREY, 0); mid.addView(inf); }
            row.addView(mid, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            if (c.streamUrl != null) {
                TextView pl = tv("▶", 18, GRN, Typeface.BOLD);
                row.addView(pl);
            }
            return row;
        }
    }

    interface Pick { void onPick(int w); }

    void glassDialog(String title, String[] items, Pick cb) {
        android.app.Dialog d = new android.app.Dialog(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackground(glass(0xF21A232C, 0xF211161C, 30));
        col.setPadding(26, 22, 26, 22);
        TextView t = tv(title, 17, TXT, Typeface.BOLD);
        t.setPadding(8, 0, 8, 14);
        col.addView(t);
        ListView lv = new ListView(this);
        lv.setDivider(null); lv.setDividerHeight(8);
        lv.setAdapter(new BaseAdapter() {
            public int getCount() { return items.length; }
            public Object getItem(int i) { return items[i]; }
            public long getItemId(int i) { return i; }
            public View getView(int i, View v, ViewGroup p) {
                TextView row = tv(items[i], 15, TXT, 0);
                row.setBackground(card(0x33FFFFFF, 20));
                row.setPadding(22, 16, 22, 16);
                return row;
            }
        });
        lv.setOnItemClickListener((p, v, pos, id) -> { d.dismiss(); cb.onPick(pos); });
        col.addView(lv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.min(items.length * 130 + 40, 900)));
        d.setContentView(col);
        if (d.getWindow() != null) d.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        d.show();
    }

    // ---------- player ----------

    VideoView video;
    int playPos, srcIdx, lastPos, stallTicks;
    boolean playerActive;
    Button srcBtn;
    final android.os.Handler watch = new android.os.Handler();
    Runnable watchdog;

    void play(int pos) {
        Chan c = shown.get(pos);
        if (c.streamUrl == null) {
            Toast.makeText(this, index == null ? "جاري تجهيز قائمة القنوات، جرب بعد قليل" : "غير متاح", Toast.LENGTH_SHORT).show();
            return;
        }
        stopWatchdog();
        playPos = pos;
        srcIdx = 0;
        playerActive = true;
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(Color.BLACK);

        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(20, 12, 20, 12);
        bar.setBackground(glass(0xFF1A232C, BG, 0));
        Button back = btn("رجوع", false);
        back.setTextSize(13); back.setPadding(20, 10, 20, 10);
        back.setOnClickListener(v -> { playerActive = false; stopWatchdog(); if (video != null) video.stopPlayback(); showList(); });
        bar.addView(back);
        TextView nm = tv(c.name, 16, TXT, Typeface.BOLD);
        nm.setGravity(Gravity.CENTER);
        nm.setSingleLine(true);
        bar.addView(nm, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        srcBtn = btn("", false);
        srcBtn.setTextSize(12); srcBtn.setPadding(14, 8, 14, 8);
        srcBtn.setOnClickListener(v -> { if (playerActive && c.srcs.size() > 1) trySrc((srcIdx + 1) % c.srcs.size()); });
        bar.addView(srcBtn);
        Button prev = btn("‹", false), next = btn("›", false);
        prev.setTextSize(20); next.setTextSize(20);
        prev.setOnClickListener(v -> step(-1));
        next.setOnClickListener(v -> step(1));
        bar.addView(prev); bar.addView(next);
        col.addView(bar);

        FrameLayout box = new FrameLayout(this);
        video = new VideoView(this);
        MediaController mc = new MediaController(this);
        mc.setAnchorView(video);
        video.setMediaController(mc);
        video.setOnErrorListener((mp, what, extra) -> { nextSrc(true); return true; });
        box.addView(video, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER));
        col.addView(box, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        root.removeAllViews();
        root.addView(col);
        trySrc(0);
        startWatchdog();
    }

    /** Switch the player to candidate i of the current channel. */
    void trySrc(int i) {
        Chan c = shown.get(playPos);
        srcIdx = i;
        Chan.Src s = c.srcs.get(i);
        srcBtn.setText("مصدر " + (i + 1) + "/" + c.srcs.size());
        srcBtn.setVisibility(c.srcs.size() > 1 ? View.VISIBLE : View.GONE);
        java.util.HashMap<String, String> headers = new java.util.HashMap<>();
        if (s.ua != null && !s.ua.isEmpty()) headers.put("User-Agent", s.ua);
        if (s.ref != null && !s.ref.isEmpty()) headers.put("Referer", s.ref);
        lastPos = -1; stallTicks = 0;
        video.stopPlayback();
        video.setVideoURI(Uri.parse(s.url), headers);
        video.start();
    }

    /** On failure/stall, advance to the next candidate; toast when exhausted. */
    void nextSrc(boolean auto) {
        if (!playerActive) return;
        Chan c = shown.get(playPos);
        if (srcIdx + 1 < c.srcs.size()) trySrc(srcIdx + 1);
        else Toast.makeText(this, "تعذر تشغيل البث الآن", Toast.LENGTH_SHORT).show();
    }

    /** Position-based stall detection: no progress for ~12s while active -> next candidate. */
    void startWatchdog() {
        stopWatchdog();
        watchdog = new Runnable() {
            public void run() {
                if (!playerActive || video == null) return;
                if (video.isPlaying()) { lastPos = video.getCurrentPosition(); stallTicks = 0; }
                else {
                    int p = video.getCurrentPosition();
                    if (p == lastPos) { if (++stallTicks >= 4) { stallTicks = 0; nextSrc(true); } }
                    else { lastPos = p; stallTicks = 0; }
                }
                watch.postDelayed(this, 3000);
            }
        };
        watch.postDelayed(watchdog, 3000);
    }

    void stopWatchdog() { if (watchdog != null) watch.removeCallbacks(watchdog); watchdog = null; }

    void step(int d) {
        int i = playPos;
        for (int k = 0; k < shown.size(); k++) {
            i = (i + d + shown.size()) % shown.size();
            if (shown.get(i).streamUrl != null) { if (video != null) video.stopPlayback(); play(i); return; }
        }
    }

    @Override protected void onDestroy() {
        playerActive = false;
        stopWatchdog();
        if (video != null) video.stopPlayback();
        super.onDestroy();
    }
}
