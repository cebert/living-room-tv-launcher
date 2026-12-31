package tv.eberts.home;

import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.provider.CalendarContract.Attendees;
import android.provider.CalendarContract.Events;
import android.provider.CalendarContract.Instances;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Weather (National Weather Service), headlines (Hacker News) and the TV's own
 * synced calendar.
 */
final class Data {
    private static final String NWS = "https://api.weather.gov/gridpoints/" + Config.NWS_GRID + "/forecast";
    private static final String HN = "https://hn.algolia.com/api/v1/search?tags=front_page&hitsPerPage=15"
            + "&attributesToRetrieve=title&attributesToHighlight=";

    static final class Day {
        String name;
        int temp;
        String sky;
    }

    static final class Weather {
        int temp;
        String sky;
        boolean daytime;
        final List<Day> days = new ArrayList<>();
    }

    static final class Event {
        String when;
        String title;
    }

    private static String get(String url) throws Exception {
        HttpURLConnection c = (HttpURLConnection) URI.create(url).toURL().openConnection();
        c.setConnectTimeout(10000);
        c.setReadTimeout(10000);
        c.setRequestProperty("User-Agent", "tv-home/1.0");
        try (InputStream in = c.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            for (int n; (n = in.read(b)) > 0;) {
                out.write(b, 0, n);
                if (out.size() > 2_000_000)
                    throw new java.io.IOException("response too large");
            }
            return out.toString("UTF-8");
        } finally {
            c.disconnect();
        }
    }

    static Weather weather() throws Exception {
        Weather w = new Weather();
        JSONArray hours = new JSONObject(get(NWS + "/hourly")).getJSONObject("properties").getJSONArray("periods");
        JSONObject now = hours.getJSONObject(0);
        for (int i = 0; i < hours.length(); i++) {
            JSONObject h = hours.getJSONObject(i);
            if (OffsetDateTime.parse(h.getString("endTime")).toInstant().isAfter(Instant.now())) {
                now = h;
                break;
            }
        }
        w.temp = now.getInt("temperature");
        w.sky = now.getString("shortForecast");
        w.daytime = now.getBoolean("isDaytime");
        JSONArray ps = new JSONObject(get(NWS)).getJSONObject("properties").getJSONArray("periods");
        LocalDate today = LocalDate.now();
        for (int i = 0; i < ps.length() && w.days.size() < 3; i++) {
            JSONObject p = ps.getJSONObject(i);
            LocalDate d = OffsetDateTime.parse(p.getString("startTime")).toLocalDate();
            if (!p.getBoolean("isDaytime") || !d.isAfter(today))
                continue;
            Day day = new Day();
            day.name = d.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.US);
            day.temp = p.getInt("temperature");
            day.sky = p.getString("shortForecast");
            w.days.add(day);
        }
        return w;
    }

    static List<String> headlines() throws Exception {
        List<String> out = new ArrayList<>();
        JSONArray hits = new JSONObject(get(HN)).getJSONArray("hits");
        for (int i = 0; i < hits.length(); i++) {
            String t = hits.getJSONObject(i).optString("title", "").trim();
            if (!t.isEmpty())
                out.add(t);
        }
        return out;
    }

    /**
     * Events for today and the next two days; null when the calendar can't be read.
     */
    static List<List<Event>> calendar(Context c) {
        if (c.checkSelfPermission(android.Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED)
            return null;
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        List<List<Event>> days = new ArrayList<>();
        List<Set<String>> seen = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            days.add(new ArrayList<>());
            seen.add(new HashSet<>());
        }
        long now = System.currentTimeMillis();
        long from = today.atStartOfDay(zone).toInstant().toEpochMilli();
        long to = today.plusDays(3).atStartOfDay(zone).toInstant().toEpochMilli();
        // All-day events are stored in UTC, so look a day either side and sort by local
        // date below.
        Uri uri = Instances.CONTENT_URI.buildUpon().appendPath(Long.toString(from - 86400000L))
                .appendPath(Long.toString(to + 86400000L)).build();
        String[] cols = { Instances.TITLE, Instances.BEGIN, Instances.END, Instances.ALL_DAY };
        String where = Instances.VISIBLE + "=1 AND (" + Instances.SELF_ATTENDEE_STATUS + " IS NULL OR "
                + Instances.SELF_ATTENDEE_STATUS + "!=" + Attendees.ATTENDEE_STATUS_DECLINED + ") AND ("
                + Instances.STATUS + " IS NULL OR " + Instances.STATUS + "!=" + Events.STATUS_CANCELED + ")";
        DateTimeFormatter clock = DateTimeFormatter.ofPattern("h:mm", Locale.US);
        try (Cursor q = c.getContentResolver().query(uri, cols, where, null,
                Instances.ALL_DAY + ", " + Instances.BEGIN)) {
            if (q == null)
                return null;
            while (q.moveToNext()) {
                boolean all = q.getInt(3) == 1;
                ZoneId z = all ? ZoneOffset.UTC : zone;
                long start = q.getLong(1);
                long end = q.getLong(2);
                String title = q.getString(0);
                if (title == null || title.isEmpty())
                    title = "Busy";
                Instant begin = Instant.ofEpochMilli(start);
                LocalDate first = begin.atZone(z).toLocalDate();
                LocalDate last = Instant.ofEpochMilli(Math.max(start, end - 1)).atZone(z).toLocalDate();
                for (int i = 0; i < 3; i++) {
                    LocalDate d = today.plusDays(i);
                    if (d.isBefore(first) || d.isAfter(last))
                        continue;
                    if (i == 0 && !all && end < now)
                        continue;
                    // Continued and all-day entries have no displayed start time.
                    boolean timed = !all && d.equals(first);
                    String key = timed ? start + ":" + title : ":" + title;
                    if (!seen.get(i).add(key))
                        continue;

                    Event event = new Event();
                    event.title = title;
                    event.when = timed ? begin.atZone(zone).format(clock) : "";
                    days.get(i).add(event);
                }
            }
        } catch (RuntimeException e) {
            android.util.Log.w("Eberts", "calendar unavailable", e);
            return null;
        }
        return days;
    }

    private Data() {
    }
}
