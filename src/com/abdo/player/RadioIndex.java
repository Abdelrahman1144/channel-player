/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-channel-player-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdo.player;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

/** radio-browser.info: free community index of publicly streaming radio stations. Second source for the radio band. */
public class RadioIndex {

    /** Ownership marker: ABDO-OWN-channel-player-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-channel-player-2026";

    static final String U1 = "https://de1.api.radio-browser.info/json/stations/search?language=arabic&hidebroken=true&order=votes&reverse=true&limit=5000";
    static final String U2 = "https://de1.api.radio-browser.info/json/stations/bycountrycodeexact/EG?hidebroken=true&order=votes&reverse=true";

    static final Set<String> DROP = new HashSet<>(Arrays.asList(
        "اذاعه", "اذاعة", "الاذاعه", "راديو", "radio", "fm", "ام", "اف", "stereo", "بث", "مباشر", "live", "من"));

    public static class S {
        String name, url, key;
        Set<String> toks = new HashSet<>(), digits = new HashSet<>();
        double _sc;
    }

    public final List<S> stations = new ArrayList<>();

    public static File cacheFile(android.content.Context c) { return new File(c.getFilesDir(), "radio_index.json"); }
    public static boolean cached(android.content.Context c) { return cacheFile(c).length() > 50000; }

    static String get(String u) throws IOException {
        HttpURLConnection con = (HttpURLConnection) new URL(u).openConnection();
        con.setConnectTimeout(30000); con.setReadTimeout(60000);
        con.setRequestProperty("User-Agent", "ChanPlayer/1.0");
        BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        char[] buf = new char[8192]; int r;
        while ((r = br.read(buf)) != -1) sb.append(buf, 0, r);
        br.close(); con.disconnect();
        return sb.toString();
    }

    public static void download(android.content.Context c) throws Exception {
        Map<String, JSONObject> byId = new LinkedHashMap<>();
        for (String u : new String[]{U1, U2}) {
            JSONArray a = new JSONArray(get(u));
            for (int i = 0; i < a.length(); i++) {
                JSONObject s = a.getJSONObject(i);
                String url = s.optString("url_resolved", "");
                if (url.isEmpty()) url = s.optString("url", "");
                if (url.isEmpty()) continue;
                JSONObject o = new JSONObject();
                o.put("name", s.optString("name", ""));
                o.put("url", url);
                byId.put(s.optString("stationuuid", url), o);
            }
        }
        JSONArray out = new JSONArray();
        for (JSONObject o : byId.values()) out.put(o);
        File tmp = new File(c.getFilesDir(), "radio_index.tmp");
        FileOutputStream fos = new FileOutputStream(tmp);
        fos.write(out.toString().getBytes("UTF-8"));
        fos.close();
        if (tmp.length() < 50000) { tmp.delete(); throw new IOException("تعذر تنزيل قائمة الإذاعات"); }
        tmp.renameTo(cacheFile(c));
    }

    public static RadioIndex load(android.content.Context c) throws Exception {
        FileInputStream in = new FileInputStream(cacheFile(c));
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int r;
        while ((r = in.read(buf)) != -1) bos.write(buf, 0, r);
        in.close();
        JSONArray a = new JSONArray(new String(bos.toByteArray(), "UTF-8"));
        RadioIndex ix = new RadioIndex();
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.getJSONObject(i);
            ix.add(o.getString("name"), o.getString("url"));
        }
        return ix;
    }

    void add(String name, String url) {
        S s = new S();
        s.name = name; s.url = url;
        String n = Match.normAr(name);
        StringBuilder kb = new StringBuilder();
        for (String t : n.split(" +")) {
            if (t.isEmpty() || DROP.contains(t) || t.matches("\\d+(\\.\\d+)?")) {
                if (t.matches("\\d+")) s.digits.add(t);
                continue;
            }
            s.toks.add(t);
            if (kb.length() > 0) kb.append(' ');
            kb.append(t);
        }
        s.key = kb.toString();
        if (!s.toks.isEmpty()) stations.add(s);
    }

    /** Best matching station for a radio channel name, or null. */
    public S best(String name) {
        List<S> all = bestAll(name);
        return all.isEmpty() ? null : all.get(0);
    }

    /** All matching stations, best first, capped. */
    public List<S> bestAll(String name) {
        List<S> out = new ArrayList<>();
        String n = Match.normAr(name);
        Set<String> ts = new HashSet<>(), dg = new HashSet<>();
        for (String t : n.split(" +")) {
            if (t.isEmpty() || DROP.contains(t)) continue;
            if (t.matches("\\d+(\\.\\d+)?")) { if (t.matches("\\d+")) dg.add(t); continue; }
            ts.add(t);
        }
        if (ts.isEmpty()) return out;
        String joined = String.join(" ", ts);
        for (S s : stations) {
            if (!dg.isEmpty() && !s.digits.isEmpty() && !dg.equals(s.digits)) continue; // Chaine 2 must not match Chaine 1
            if (s.key.equals(joined)) { out.add(0, s); continue; }
            int inter = 0; for (String t : ts) if (s.toks.contains(t)) inter++;
            if (inter == 0) continue;
            Set<String> u = new HashSet<>(ts); u.addAll(s.toks);
            double sc = (double) inter / u.size();
            boolean cont = Math.min(ts.size(), s.toks.size()) >= 2 && (s.toks.containsAll(ts) || ts.containsAll(s.toks));
            if (cont) sc += 0.4;
            s._sc = sc;
            if (sc >= 0.6) out.add(s);
        }
        S head = out.isEmpty() ? null : out.get(0);
        if (head != null && head.key.equals(joined)) out.remove(0);
        Collections.sort(out, (a, b) -> Double.compare(b._sc, a._sc));
        if (head != null) out.add(0, head);
        return out.size() > 4 ? out.subList(0, 4) : out;
    }
}
