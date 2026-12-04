/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-channel-player-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdo.player;

import com.abdo.sunedit.Chmax;
import com.abdo.sunedit.ChmaxDb;
import com.abdo.sunedit.Db;
import com.abdo.sunedit.Detect;
import com.abdo.sunedit.GxDb;
import com.abdo.sunedit.Montage;

import java.util.ArrayList;
import java.util.List;

/** One channel in the player list. Built from any supported file model. */
public class Chan {

    /** Ownership marker: ABDO-OWN-channel-player-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-channel-player-2026";

    public String name = "";
    public int num;            // 1-based receiver-style number inside its band (TV / radio)
    public String sat = "";    // satellite name, empty when unknown
    public String fav = "";    // favorite list name, empty when none
    public boolean hd, scr, radio;
    public String streamUrl;   // first matched public stream, null = unmatched
    public String streamName;  // first matched stream label
    public String ua, ref;     // headers of the first stream
    public final List<Src> srcs = new ArrayList<>(); // all candidate streams from every legit source

    /** One playable candidate stream. */
    public static class Src {
        public String url, name, ua, ref, src;
        Src(String url, String name, String ua, String ref, String src) {
            this.url = url; this.name = name; this.ua = ua; this.ref = ref; this.src = src;
        }
    }

    public void setSrcs(List<Src> list) {
        srcs.clear();
        srcs.addAll(list);
        if (srcs.isEmpty()) { streamUrl = null; streamName = null; ua = ref = null; }
        else { Src s0 = srcs.get(0); streamUrl = s0.url; streamName = s0.name; ua = s0.ua; ref = s0.ref; }
    }

    public static class File {
        public final List<Chan> tv = new ArrayList<>();
        public final List<Chan> radio = new ArrayList<>();
        public String type = "";
    }

    /** Detect + parse any supported file into a channel list. */
    public static File open(byte[] raw) throws Exception {
        File f = new File();
        if (raw.length > 4 && raw[0] == 'd' && raw[1] == 'b' && raw[2] == '1' && raw[3] == '5') {
            f.type = "Sunplus";
            fromDb(f, Db.parse(raw));
        } else if (Chmax.looksLike(raw)) {
            f.type = "CHMax";
            fromDb(f, ChmaxDb.from(Chmax.parse(raw)));
        } else if (Detect.prefix(raw, "CDX\0")) {
            f.type = "GX";
            fromDb(f, GxDb.parse(raw));
        } else if (Montage.looksLike(raw)) {
            f.type = "Montage";
            try {
                Montage m = Montage.parse(raw);
                for (Montage.Ch c : m.tv) { Chan ch = new Chan(); ch.name = Montage.name(m, c).trim(); ch.radio = false; f.tv.add(ch); }
                for (Montage.Ch c : m.radio) { Chan ch = new Chan(); ch.name = Montage.name(m, c).trim(); ch.radio = true; f.radio.add(ch); }
            } catch (Exception full) {
                java.util.List<java.util.List<String>> lr = MontLite.scan(raw);
                if (lr == null || lr.get(0).isEmpty()) throw full;
                for (String n : lr.get(0)) { Chan ch = new Chan(); ch.name = n; f.tv.add(ch); }
                for (String n : lr.get(1)) { Chan ch = new Chan(); ch.name = n; ch.radio = true; f.radio.add(ch); }
                f.type = "Montage*";
            }
        } else {
            throw new Exception("صيغة الملف غير مدعومة");
        }
        for (int i = 0; i < f.tv.size(); i++) f.tv.get(i).num = i + 1;
        for (int i = 0; i < f.radio.size(); i++) f.radio.get(i).num = i + 1;
        return f;
    }

    static void fromDb(File f, Db d) {
        for (byte[] c : d.tv) f.tv.add(one(d, c, false));
        for (byte[] c : d.radio) f.radio.add(one(d, c, true));
    }

    static Chan one(Db d, byte[] c, boolean radio) {
        Chan ch = new Chan();
        ch.name = Db.chName(c).trim();
        ch.radio = radio;
        ch.sat = d.satOf(c);
        if ("?".equals(ch.sat)) ch.sat = "";
        ch.hd = Db.chHd(c);
        ch.scr = Db.chScr(c);
        ch.fav = Db.favName(Db.chFav(c));
        if ("بدون".equals(ch.fav)) ch.fav = "";
        return ch;
    }
}
