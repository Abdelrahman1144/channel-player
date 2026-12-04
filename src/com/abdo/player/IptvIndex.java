/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-channel-player-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdo.player;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

/** iptv-org public playlist: download once, cache on disk, fuzzy-match channel names. */
public class IptvIndex {

    /** Ownership marker: ABDO-OWN-channel-player-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-channel-player-2026";

    // Legitimately free public stream lists only (verified research): iptv-org community index,
    // TDTChannels (public FTA broadcasts). No scraped restreams, no paid-channel pirate lists.
    public static final String[][] SOURCES = {
        {"iptv", "https://iptv-org.github.io/iptv/index.m3u"},
        {"tdt",  "https://www.tdtchannels.com/lists/tv.m3u"},
    };

    public static class E { String name, norm, squash, url, cc, ua, ref, src = "iptv"; double _score; int _extra; double _frac; }

    public final List<E> entries = new ArrayList<>();
    final Map<String, List<E>> byNorm = new HashMap<>(), bySquash = new HashMap<>();
    final Map<String, Set<Integer>> tokIdx = new HashMap<>();

    public static File cacheFile(android.content.Context c) { return new File(c.getFilesDir(), "iptv_index.m3u"); }
    public static boolean cached(android.content.Context c) { return cacheFile(c).length() > 100000; }

    public static void download(android.content.Context c) throws IOException {
        File tmp = new File(c.getFilesDir(), "iptv_index.tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        IOException fail = null;
        for (String[] src : SOURCES) {
            try {
                HttpURLConnection con = (HttpURLConnection) new URL(src[1]).openConnection();
                con.setConnectTimeout(30000); con.setReadTimeout(60000);
                con.setRequestProperty("User-Agent", "ChanPlayer/1.0");
                InputStream in = new BufferedInputStream(con.getInputStream());
                out.write(("#SRC:" + src[0] + "\n").getBytes("UTF-8"));
                byte[] buf = new byte[65536]; int r;
                while ((r = in.read(buf)) != -1) out.write(buf, 0, r);
                in.close(); con.disconnect();
            } catch (IOException e) { fail = e; } // keep sources that did download
        }
        out.close();
        if (tmp.length() < 100000) { tmp.delete(); throw fail != null ? fail : new IOException("تعذر تنزيل قائمة القنوات"); }
        tmp.renameTo(cacheFile(c));
    }

    public static IptvIndex load(android.content.Context c) throws IOException {
        IptvIndex ix = new IptvIndex();
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(cacheFile(c)), "UTF-8"));
        String line, curName = null, curId = "", curUa = null, curRef = null, curSrc = "iptv";
        while ((line = br.readLine()) != null) {
            if (line.startsWith("#SRC:")) { curSrc = line.substring(5).trim(); continue; }
            if (line.startsWith("#EXTINF")) {
                int ci = line.indexOf(','); curName = ci >= 0 ? line.substring(ci + 1).trim() : "";
                curId = attr(line, "tvg-id");
                curUa = attr(line, "http-user-agent"); curRef = attr(line, "http-referrer");
            } else if (line.length() > 0 && !line.startsWith("#") && curName != null) {
                String n = Match.norm(curName);
                if (!n.isEmpty()) {
                    E e = new E();
                    e.name = curName; e.norm = n; e.squash = n.replace(" ", ""); e.url = line.trim();
                    int dot = curId.lastIndexOf('.'); int at = curId.indexOf('@');
                    e.cc = dot >= 0 ? curId.substring(dot + 1, at > dot ? at : curId.length()) : "";
                    e.ua = curUa; e.ref = curRef; e.src = curSrc;
                    ix.add(e);
                }
                curName = null;
            }
        }
        br.close();
        return ix;
    }

    static String attr(String line, String k) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(k + "=\"([^\"]*)\"").matcher(line);
        return m.find() ? m.group(1) : "";
    }

    void add(E e) {
        int i = entries.size(); entries.add(e);
        byNorm.computeIfAbsent(e.norm, k -> new ArrayList<>()).add(e);
        bySquash.computeIfAbsent(e.squash, k -> new ArrayList<>()).add(e);
        for (String t : e.norm.split(" +")) if (t.length() >= 2) tokIdx.computeIfAbsent(Match.stem(t), k -> new HashSet<>()).add(i);
    }

    static E pick(List<E> es) {
        for (E e : es) if (Match.ARAB_CC.contains(e.cc)) return e;
        return es.get(0);
    }

    /** Best matching stream for a channel name, or null. */
    public E best(String name) {
        List<E> all = bestAll(name);
        return all.isEmpty() ? null : all.get(0);
    }

    static void addOrdered(List<E> out, List<E> es) {
        if (es == null) return;
        for (E e : es) if (Match.ARAB_CC.contains(e.cc)) out.add(e);
        for (E e : es) if (!Match.ARAB_CC.contains(e.cc)) out.add(e);
    }

    /** All matching streams for a channel name, best first, deduped by URL, capped. */
    public List<E> bestAll(String name) {
        List<E> out = new ArrayList<>();
        String n = Match.norm(name);
        if (n.isEmpty()) return out;
        addOrdered(out, byNorm.get(n));
        addOrdered(out, bySquash.get(n.replace(" ", "")));
        if (Match.hasArabic(name)) {
            out.addAll(bestArabicAll(name));
        } else {
            String[] toks = n.split(" +");
            boolean shortName = toks.length == 1 && toks[0].length() <= 3;
            if (!shortName) { // short names: exact/squash only, avoids false positives
                Set<Integer> cand = new HashSet<>();
                for (String t : toks) if (t.length() >= 2) { Set<Integer> s = tokIdx.get(Match.stem(t)); if (s != null) cand.addAll(s); }
                List<E> ranked = new ArrayList<>();
                for (int i : cand) {
                    E e = entries.get(i);
                    double s = Match.score(n, e.norm);
                    if (!Match.ARAB_CC.contains(e.cc) && !e.cc.isEmpty()) s -= 0.1;
                    if (s >= 0.55) { e._score = s; ranked.add(e); }
                }
                Collections.sort(ranked, (a, b) -> Double.compare(b._score, a._score));
                out.addAll(ranked);
            }
        }
        List<E> dedup = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (E e : out) if (seen.add(e.url)) dedup.add(e);
        return dedup.size() > 6 ? dedup.subList(0, 6) : dedup;
    }

    /** Arabic name: match on its Latin projection (mapped tokens only, so unmapped Arabic words never hurt). */
    List<E> bestArabicAll(String name) {
        List<E> out = new ArrayList<>();
        java.util.List<String> mapped = Match.mappedTokens(name);
        if (mapped.isEmpty()) return out;
        java.util.TreeSet<String> sorted = new java.util.TreeSet<>(mapped);
        String pa = Match.PROJ_ALIAS.get(String.join(" ", sorted));
        if (pa != null) { mapped = java.util.Arrays.asList(pa.split(" +")); }
        boolean anyLetter = false;
        for (String t : mapped) if (!t.matches("\\d+")) { anyLetter = true; break; }
        if (!anyLetter) return out; // pure-number projections false-match too easily
        StringBuilder j = new StringBuilder();
        for (String t : mapped) j.append(t);
        addOrdered(out, bySquash.get(j.toString()));
        Set<String> ms = new HashSet<>();
        for (String t : mapped) ms.add(Match.stem(t));
        Set<Integer> cand = new HashSet<>();
        for (String t : ms) { Set<Integer> s = tokIdx.get(t); if (s != null) cand.addAll(s); }
        List<E> full = new ArrayList<>(), part = new ArrayList<>();
        for (int i : cand) {
            E e = entries.get(i);
            Set<String> ps = new HashSet<>();
            for (String t : e.norm.split(" +")) if (t.length() >= 2) ps.add(Match.stem(t));
            int inter = 0; for (String t : ms) if (ps.contains(t)) inter++;
            if (inter == ms.size()) { e._extra = ps.size() - inter; full.add(e); }
            else if (inter > 0) { e._frac = (double) inter / ms.size(); if (e._frac >= 0.75) part.add(e); }
        }
        Collections.sort(full, (a, b) -> {
            boolean aa = Match.ARAB_CC.contains(a.cc), ab = Match.ARAB_CC.contains(b.cc);
            if (aa != ab) return aa ? -1 : 1;
            return Integer.compare(a._extra, b._extra);
        });
        Collections.sort(part, (a, b) -> {
            int c = Double.compare(b._frac, a._frac);
            if (c != 0) return c;
            boolean aa = Match.ARAB_CC.contains(a.cc), ab = Match.ARAB_CC.contains(b.cc);
            return aa == ab ? 0 : (aa ? -1 : 1);
        });
        out.addAll(full);
        out.addAll(part);
        return out;
    }

    /** Match a whole file's channels (all candidates into ch.srcs); returns matched count. */
    public int apply(Chan.File f) {
        int hit = 0;
        for (List<Chan> band : new List[]{f.tv, f.radio})
            for (Chan ch : band) {
                List<E> es = ch.name.isEmpty() ? new ArrayList<>() : bestAll(ch.name);
                List<Chan.Src> ss = new ArrayList<>();
                for (E e : es) ss.add(new Chan.Src(e.url, e.name, e.ua, e.ref, e.src));
                ch.setSrcs(ss);
                if (ch.streamUrl != null) hit++;
            }
        return hit;
    }
}
