package com.abdo.player;

import java.util.ArrayList;
import java.util.List;

/**
 * Read-only Montage-family scanner for layouts Montage.parse does not cover
 * (*^_^ name-at-tail 48B variants and unmapped 0x12345678 variants).
 * Finds UTF-16LE name strings, drops satellite-table entries, clusters by gap,
 * and returns the biggest clusters as TV / radio (order preserved). Viewing only.
 */
public class MontLite {

    static boolean okChar(int ch) {
        return (ch >= 0x0600 && ch <= 0x06FF) || (ch >= 0x0750 && ch <= 0x077F)
            || ch == 0x20 || ch == 0x2D || ch == 0x2E || ch == 0x27 || ch == 0x26 || ch == 0x28 || ch == 0x29 || ch == 0x2B
            || (ch >= 0x30 && ch <= 0x39) || (ch >= 0x41 && ch <= 0x5A) || (ch >= 0x61 && ch <= 0x7A);
    }

    static boolean hasLetter(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 0x0600 && c <= 0x06FF) || Character.isLetter(c)) return true;
        }
        return false;
    }

    static final String[] SAT_WORDS = {"EUTELSAT", "ASTRA", "NILESAT", "NILE SAT", "HOTBIRD", "INTELSAT", "ARABSAT",
        "BADR", "YAMAL", "AMOS", "THOR", "TURKSAT", "ESHAIL", "EXPRESS", "ASIASAT", "APSTAR", "MEASAT",
        "THAICOM", "VINASAT", "KOREASAT", "JCSAT", "BSAT", "SUPERBIRD", "KAZSAT", "AZERSPACE", "BELINTERSAT",
        "ALCOMSAT", "NIGCOMSAT", "RASCOM", "YAHSAT", "HELLAS", "BULGARIASAT", "MONACOSAT", "HISPASAT",
        "AMAZONAS", "BRASILSAT", "STAR ONE", "ANIK", "GALAXY", "TELSTAR", "ECHOSTAR", "SPACEWAY", "TUPAC",
        "ARSAT", "TELKOM", "PALAPA", "LAOSAT", "TURKMENALEM", "NSS", "ABS ", "ATLANTIC BIRD", "EUROBIRD", "SES "};

    static boolean satLike(String s) {
        String u = s.toUpperCase().trim();
        for (String w : SAT_WORDS) if (u.contains(w)) return true;
        return false;
    }

    static class Hit { int off; String name; }

    /** Returns TV and radio name lists (radio may be empty). Null on failure. */
    public static List<List<String>> scan(byte[] d) {
        List<Hit> hits = new ArrayList<>();
        int n = d.length;
        int i = 0x20;
        while (i + 2 < n) {
            int run = 0;
            while (i + 2 * run + 1 < n && okChar((d[i + 2 * run] & 0xFF) | ((d[i + 2 * run + 1] & 0xFF) << 8))) run++;
            if (run >= 3 && run <= 60) {
                String s;
                try { s = new String(d, i, 2 * run, "UTF-16LE").trim(); }
                catch (Exception e) { s = ""; }
                if (s.length() >= 3 && hasLetter(s) && !satLike(s)) {
                    Hit h = new Hit(); h.off = i; h.name = s; hits.add(h);
                }
            }
            i += Math.max(2 * run, 2);
        }
        // cluster by gap
        List<List<Hit>> clusters = new ArrayList<>();
        List<Hit> cur = new ArrayList<>();
        long last = -1000000000L;
        for (Hit h : hits) {
            if (h.off - last > 4096) { if (cur.size() >= 15) clusters.add(cur); cur = new ArrayList<>(); }
            cur.add(h); last = h.off;
        }
        if (cur.size() >= 15) clusters.add(cur);
        if (clusters.isEmpty()) return null;
        java.util.Collections.sort(clusters, (x, y) -> y.size() - x.size());
        List<List<String>> out = new ArrayList<>();
        List<String> tv = new ArrayList<>();
        for (Hit h : clusters.get(0)) tv.add(h.name);
        out.add(tv);
        List<String> radio = new ArrayList<>();
        if (clusters.size() > 1 && clusters.get(1).size() >= 25) for (Hit h : clusters.get(1)) radio.add(h.name);
        out.add(radio);
        return out;
    }
}
