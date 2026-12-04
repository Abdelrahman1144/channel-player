/*
 * Copyright (c) 2026 Abdelrahman A. Saeed. All rights reserved.
 * Ownership marker: ABDO-OWN-channel-player-2026
 * Copying, modification or redistribution without the owner's personal
 * permission, marked with the ownership marker above, is not permitted.
 */
package com.abdo.player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** Fuzzy channel-name matching against the iptv-org playlist (Latin names). */
public class Match {

    /** Ownership marker: ABDO-OWN-channel-player-2026 */
    public static final String OWNER_MARK = "ABDO-OWN-channel-player-2026";


    static final Map<String, String> WORD = new HashMap<>();
    static final Map<String, String> ALIAS = new HashMap<>();
    static final Map<String, String> PROJ_ALIAS = new HashMap<>();
    static final Set<String> STOP = new HashSet<>();
    static final Set<String> ARAB_CC = new HashSet<>();

    static {
        for (String w : new String[]{"hd","sd","fhd","uhd","tv","4k","hevc","the","channel","sat"}) STOP.add(w);
        for (String c : new String[]{"eg","sa","ae","ma","dz","tn","ly","iq","jo","sy","kw","qa","bh","om","ye","ps","sd","lb","mr","so","dj","km","td","er"}) ARAB_CC.add(c);
        String[][] pairs = {
            {"قناه",""},{"قناة",""},{"الفضائيه",""},{"الفضائية",""},{"تلفزيون",""},
            {"النيل","nile"},{"نايل","nile"},{"دراما","drama"},{"رياضه","sports"},{"رياضة","sports"},{"سبورت","sports"},
            {"افلام","cinema"},{"سينما","cinema"},{"اطفال","kids"},{"قران","quran"},
            {"اخبار","news"},{"اليوم","today"},{"مصر","masr"},{"القاهره","cairo"},{"القاهرة","cairo"},
            {"العربيه","al arabiya"},{"العربية","al arabiya"},{"الحدث","al hadath"},{"الجزيره","al jazeera"},{"الجزيرة","al jazeera"},
            {"روتانا","rotana"},{"دبي","dubai"},{"ابوظبي","abudhabi"},{"الكويت","kuwait"},
            {"السعوديه","saudi"},{"السعودية","saudi"},{"العراقيه","iraqia"},{"العراقية","iraqia"},{"تونس","tunisia"},
            {"الجزائر","algerie"},{"المغربيه","2m"},{"المغربية","2m"},{"الشرقيه","sharqiya"},{"الشرقية","sharqiya"},
            {"المحور","mehwar"},{"الحياه","al hayat"},{"الحياة","al hayat"},{"النهار","al nahar"},{"اون","on"},
            {"رؤيا","roya"},{"الكاس","alkass"},{"الشروق","al shorouk"},{"زمان","zaman"},{"كلاسيك","classic"},
            {"بلدي","baladi"},{"شعبي","shaabi"},{"اغاني","songs"},{"مزيكا","music"},{"موسيقي","music"},{"موسيقى","music"},
            {"طيور","toyor"},{"الجنه","aljannah"},{"الجنة","aljannah"},{"سبيستون","spacetoon"},{"ماجد","majid"},{"براعم","baraem"},
            {"الاولي","1"},{"الاولى","1"},{"الثانيه","2"},{"الثانية","2"},{"الثالثه","3"},{"الثالثة","3"},{"الرابعه","4"},{"الرابعة","4"},
            {"المصريه","al masriya"},{"المصرية","al masriya"},{"صدي","sada"},{"صدى","sada"},{"البلد","al balad"},{"الشمس","al shams"},
            {"ميكس","mix"},{"كايرو","cairo"},{"الاهلي","alahly"},{"الزمالك","zamalek"},
            {"النصر","alnasr"},{"الرحمه","alrahma"},{"الرحمة","alrahma"},{"الحكمه","alhikma"},{"الحكمة","alhikma"},{"المجد","almajd"},
            {"اقرا","iqraa"},{"المستقبل","almustaqbal"},{"الرساله","alresalah"},{"الرسالة","alresalah"},
            {"وصال","wesal"},{"العفاسي","alafasy"},{"بدايه","bedaya"},{"بداية","bedaya"},
            {"دجله","dijlah"},{"دجلة","dijlah"},{"الرافدين","alrafidain"},{"الفلوجه","fallujah"},
            {"سامرا","samarra"},{"سامراء","samarra"},{"كوردستان","kurdistan"},{"كردستان","kurdistan"},
            {"الغد","alghad"},{"المشرق","almashreq"},{"العهد","alahd"},{"الفرات","alforat"},
            {"اسيا","asia"},{"الانوار","alanwar"},{"كربلاء","karbala"},
            {"الحسين","alhussain"},{"الزهراء","alzahraa"},
            {"مسلسلات","series"},{"كوميدي","comedy"},{"وثائقي","docu"},{"وثائقيه","docu"},{"طبيعه","nature"},
            {"مباشر","live"},{"لايف","live"},{"بث","live"},{"ام","m"},{"بي","b"},{"سي","c"},
            {"القران","quran"},{"الكريم",""},{"السنه","sunnah"},{"السنة","sunnah"},{"النبويه",""},{"النبوية",""},
            {"مكه","makkah"},{"مكة","makkah"},{"المدينه","madinah"},{"المدينة","madinah"},{"الاقصي","aqsa"},
            {"الحرم","haram"},{"الحرمين","haramain"},{"الشارقه","sharjah"},{"الشارقة","sharjah"},
            {"قطر","qatar"},{"البحرين","bahrain"},{"الاردن","jordan"},{"فلسطين","palestine"},{"ليبيا","libya"},
            {"اليمن","yemen"},{"سلطنه","oman"},{"سلطنة","oman"},{"عمان","oman"},{"الامارات","uae"},{"لبنان","lebanon"},
            {"العراق","iraq"},{"السودان","sudan"},{"موريتانيا","mauritania"},{"الصومال","somalia"},{"تشاد","chad"},
            {"الوطنيه","watani"},{"الوطنية","watani"},{"المنار","al manar"},{"الميادين","al mayadeen"},
            {"المسيره","al masirah"},{"المسيرة","al masirah"},{"العالم","al alam"},{"الكوثر","al kawthar"},
            {"العاصمه","al asema"},{"العاصمة","al asema"},{"روسيا","rt"},{"فرانس","france"},
            {"توب","top"},{"الناس","al nas"},{"الفتح","al fath"},{"سهيل","suhail"},
            {"افريقيا","africa"},{"أفريقيا","africa"},{"ابوظبي","abu dhabi"},{"ابو ظبي","abu dhabi"},
            {"ي",""},{"ا",""},{"ة",""},{"س","c"},{"ب","b"},{"م","m"},
        };
        for (String[] p : pairs) WORD.put(p[0], p[1]);
        String[][] alias = {
            {"القران الكريم","al quran kareem"},{"قناه القران الكريم","al quran kareem"},{"اذاعه القران الكريم","holy quran radio"},{"مصر قران","holy quran radio"},
            {"السنه النبويه","sunnah nabawiyah"},{"قناه السنه النبويه","sunnah nabawiyah"},{"السنه النبويه مباشر","sunnah nabawiyah"},{"المدينه المنوره","sunnah nabawiyah"},
            {"السعوديه","al saudiya"},{"السعوديه الان","al saudiya alaan"},
            {"قناه مكه","makkah"},{"مكه المكرمه","makkah"},{"قناه المدينه","madinah"},
            {"الجزيره مباشر","aljazeera"},{"العربيه الحدث","alarabiya alhadath"},{"روسيا اليوم","rt arabic"},
            {"فرانس 24","france 24"},{"سبيس تون","spacetoon"},{"روتانا خليجيه","rotana khalejia"},
            {"الشارقه","sharjah"},{"البحرين","bahrain"},{"قطر","qatar"},{"الجزيره","aljazeera"},{"العربيه","alarabiya"},{"الحدث","alhadath"},
        };
        for (String[] p : alias) ALIAS.put(p[0], p[1]);
        PROJ_ALIAS.put("quran saudi", "quran kareem");   // قناة القرآن الكريم السعودية = Al Quran Al Kareem TV
        PROJ_ALIAS.put("saudi sunnah", "sunnah nabawiyah"); // قناة السنة النبوية = Al Sunnah Al Nabawiyah TV
    }

    public static String normAr(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= 0x064B && c <= 0x0652 || c == 0x0670 || c == 0x0640) continue; // diacritics + tatweel
            switch (c) {
                case 'أ': case 'إ': case 'آ': case 'ٱ': c = 'ا'; break;
                case 'ة': c = 'ه'; break;
                case 'ى': c = 'ي'; break;
                case 'ؤ': c = 'و'; break;
                case 'ئ': c = 'ي'; break;
            }
            if (Character.isLetterOrDigit(c) || c == ' ') sb.append(Character.toLowerCase(c)); else sb.append(' ');
        }
        return sb.toString().trim().replaceAll(" +", " ");
    }

    public static String normEn(String s) {
        s = s.replaceAll("\\(\\d+p[^)]*\\)", " ").replaceAll("\\[[^]]*\\]", " ").toLowerCase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9')) sb.append(c); else sb.append(' ');
        }
        String[] toks = sb.toString().trim().split(" +");
        StringBuilder out = new StringBuilder();
        for (String t : toks) if (!t.isEmpty() && !STOP.contains(t)) { if (out.length() > 0) out.append(' '); out.append(t); }
        return out.toString();
    }

    public static boolean hasArabic(String s) {
        for (int i = 0; i < s.length(); i++) if (s.charAt(i) >= 0x0600 && s.charAt(i) <= 0x06FF) return true;
        return false;
    }

    /** Normalized match key: Arabic names pass through the word map; Latin through normEn. */
    public static String norm(String s) {
        if (!hasArabic(s)) return normEn(s);
        String[] toks = normAr(s).split(" +");
        StringBuilder out = new StringBuilder();
        for (String t : toks) {
            if (t.isEmpty()) continue;
            String r = WORD.get(t);
            if (r == null) {
                String t2 = t.startsWith("لل") || t.startsWith("ال") ? t.substring(2) : t;
                r = WORD.get(t2);
                if (r == null) r = WORD.get("ال" + t2);
                if (r == null) r = t2;
            }
            if (!r.isEmpty()) { if (out.length() > 0) out.append(' '); out.append(r); }
        }
        return out.toString();
    }

    public static String stem(String t) { return t.length() > 3 && t.endsWith("s") ? t.substring(0, t.length() - 1) : t; }

    /** Latin projection of an Arabic name: only tokens that map to Latin words. Empty if none. */
    public static java.util.List<String> mappedTokens(String arabicName) {
        java.util.List<String> out = new java.util.ArrayList<>();
        String al = ALIAS.get(normAr(arabicName));
        if (al != null) { for (String t : al.split(" +")) out.add(t); return out; }
        for (String t : normAr(arabicName).split(" +")) {
            if (t.isEmpty()) continue;
            // split on digit AND script boundaries: stretched names like س3ى or قرانHD
            for (String t0 : t.split("(?<=\\p{IsDigit})(?=\\p{IsLetter})|(?<=\\p{IsLetter})(?=\\p{IsDigit})|(?<=[\\p{IsArabic}])(?=[a-z])|(?<=[a-z])(?=[\\p{IsArabic}])")) {
                if (t0.matches("\\d+")) { out.add(t0); continue; }
                if (t0.matches("[a-z]+")) { if (t0.length() >= 2 && !STOP.contains(t0)) out.add(t0); continue; } // embedded Latin brand: MBC, CN
                String r = WORD.get(t0);
                if (r == null) {
                    String t2 = t0.startsWith("لل") || t0.startsWith("ال") ? t0.substring(2) : t0;
                    r = WORD.get(t2);
                    if (r == null) r = WORD.get("ال" + t2);
                    if (r == null) continue; // unmapped Arabic token: dropped, does not hurt the score
                }
                if (!r.isEmpty()) for (String x : r.split(" +")) out.add(x);
            }
        }
        return out;
    }

    /** 0..1 similarity between a normalized receiver name and a normalized playlist name. */
    public static double score(String n, String pn) {
        Set<String> ts = new HashSet<>(); for (String t : n.split(" +")) if (t.length() >= 2) ts.add(stem(t));
        Set<String> ps = new HashSet<>(); for (String t : pn.split(" +")) if (t.length() >= 2) ps.add(stem(t));
        if (ts.isEmpty() || ps.isEmpty()) return 0;
        int inter = 0; for (String t : ts) if (ps.contains(t)) inter++;
        Set<String> u = new HashSet<>(ts); u.addAll(ps);
        double jac = (double) inter / u.size();
        boolean cont = ps.containsAll(ts) || ts.containsAll(ps);
        return jac * 0.6 + (cont ? 0.4 : 0);
    }
}
