package tv.eberts.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.View;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * The notebook page: title, clock, weather, calendar and one quiet headline.
 * Drawn on a 1920 x 1080 grid.
 */
final class Page extends View {
    Look look = Look.NIGHT;
    Data.Weather weather;
    List<List<Data.Event>> events;
    String headline = "";
    float intro = 1f;
    /** Full-screen calendar in place of the weather and tiles. */
    boolean agenda;
    private final String title = getContext().getApplicationInfo().loadLabel(getContext().getPackageManager())
            .toString();
    /**
     * Counts up while the page is showing; busy days use it to turn to their next
     * few events.
     */
    int flip;

    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    Page(Context c) {
        super(c);
        text.setTypeface(Look.HAND);
        line.setStrokeCap(Paint.Cap.ROUND);
    }

    private void write(Canvas c, String s, float x, float y, float size, int color, Paint.Align align, float max) {
        text.setTextSize(size);
        text.setColor(color);
        text.setTextAlign(align);
        c.drawText(max > 0 ? TextUtils.ellipsize(s, text, max, TextUtils.TruncateAt.END).toString() : s, x, y, text);
    }

    private void write(Canvas c, String s, float x, float y, float size, int color) {
        write(c, s, x, y, size, color, Paint.Align.LEFT, 0);
    }

    @Override
    protected void onDraw(Canvas c) {
        c.drawColor(look.paper);
        c.save();
        c.scale(getWidth() / 1920f, getHeight() / 1080f);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeWidth(3);
        line.setColor(look.rule);
        for (int y = 216; y < 1080; y += 96)
            c.drawLine(0, y, 1920, y, line);
        line.setColor(look.margin);
        line.setStrokeWidth(4);
        c.drawLine(120, 0, 120, 1080, line);

        c.save();
        c.clipRect(0, 0, 173 + 900 * intro, 200);
        write(c, title, 173, 140, 112, look.text);
        c.restore();
        write(c, LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm", Locale.US)), 1843, 118, 92, look.text,
                Paint.Align.RIGHT, 0);
        write(c, LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.US)), 1843, 168, 36,
                look.soft, Paint.Align.RIGHT, 0);

        if (!agenda) {
            c.save();
            c.translate(0, -100);
            drawWeather(c);
            c.restore();
        }
        drawCalendar(c);
        if (!headline.isEmpty()) {
            line.setStyle(Paint.Style.FILL);
            line.setColor(0xFFFF6600);
            c.drawRect(173, 1027, 203, 1057, line);
            line.setStyle(Paint.Style.STROKE);
            line.setStrokeWidth(3);
            line.setColor(0xFFFFFFFF);
            c.drawLine(181, 1034, 188, 1043, line);
            c.drawLine(195, 1034, 188, 1043, line);
            c.drawLine(188, 1043, 188, 1051, line);
            write(c, headline, 217, 1052, 26, look.dim, Paint.Align.LEFT, 1040);
        }
        c.restore();
    }

    private void drawWeather(Canvas c) {
        if (weather == null) {
            write(c, "Weather is on its way", 173, 850, 36, look.soft);
            return;
        }
        sky(c, weather.sky, !weather.daytime, 225, 830, 1.25f);
        write(c, weather.temp + "\u00B0", 300, 865, 100, look.text);
        write(c, weather.sky, 173, 950, 36, look.soft, Paint.Align.LEFT, 330);
        float x = 575;
        for (Data.Day d : weather.days) {
            write(c, d.name, x, 812, 36, look.soft, Paint.Align.CENTER, 0);
            sky(c, d.sky, false, x, 868, .8f);
            write(c, d.temp + "\u00B0", x, 952, 42, look.text, Paint.Align.CENTER, 0);
            x += 128;
        }
    }

    private void drawCalendar(Canvas c) {
        float x = agenda ? 173 : 920, w = agenda ? 540 : 290, y = agenda ? 270 : 712;
        for (int i = 0; i < 3; i++, x += w + 25) {
            String name = i == 0 ? "Today"
                    : i == 1 ? "Tomorrow"
                            : LocalDate.now().plusDays(2).format(DateTimeFormatter.ofPattern("EEEE", Locale.US));
            write(c, name, x, y, agenda ? 48 : 36, look.soft);
            int pages = events == null ? 1 : pages(events.get(i).size());
            if (pages > 1)
                write(c, (flip % pages + 1) + " of " + pages, x + w, y, 26, look.dim, Paint.Align.RIGHT, 0);
            if (events == null) {
                if (i == 0)
                    write(c, "Calendar is off", x, y + 48, 32, look.dim, Paint.Align.LEFT, w);
            } else if (events.get(i).isEmpty()) {
                write(c, "Nothing planned", x, y + 48, 32, look.dim, Paint.Align.LEFT, w);
            } else if (agenda) {
                drawDay(c, events.get(i), x, y + 24, w, 34, 46);
            } else {
                drawDay(c, events.get(i), x, y + 16, w, 30, 40);
            }
        }
    }

    private int rows() {
        return agenda ? 15 : 7;
    }

    private int pages(int count) {
        return Math.max(1, (count + rows() - 1) / rows());
    }

    boolean hasMorePages() {
        if (events != null)
            for (List<Data.Event> day : events)
                if (pages(day.size()) > 1)
                    return true;
        return false;
    }

    /**
     * Titles wrap when there is room and take one line each when there isn't; very
     * busy days turn pages.
     */
    private void drawDay(Canvas c, List<Data.Event> day, float x, float top, float w, float size, float step) {
        int rows = rows(), each = day.size() * 2 <= rows ? 2 : 1, row = 0;
        int first = flip % pages(day.size()) * rows, end = Math.min(day.size(), first + rows);
        for (int k = first; k < end; k++) {
            Data.Event e = day.get(k);
            String full = e.when.isEmpty() ? e.title : e.when + " " + e.title;
            text.setTextSize(size);
            text.setColor(look.text);
            text.setTextAlign(Paint.Align.LEFT);
            StaticLayout l = StaticLayout.Builder.obtain(full, 0, full.length(), text, (int) w).setMaxLines(each)
                    .setEllipsize(TextUtils.TruncateAt.END).setIncludePad(false).build();
            for (int n = 0; n < l.getLineCount(); n++, row++) {
                boolean cut = l.getEllipsisCount(n) > 0;
                String part = full.substring(l.getLineStart(n), cut ? full.length() : l.getLineEnd(n)).trim();
                write(c, part, x, top + row * step + size, size, look.text, Paint.Align.LEFT, w);
            }
        }
    }

    /** Small hand-drawn weather icon centered on x, y. */
    private void sky(Canvas c, String forecast, boolean night, float x, float y, float s) {
        String f = forecast.toLowerCase(Locale.US);
        boolean snow = f.contains("snow") || f.contains("flurr") || f.contains("sleet") || f.contains("ice");
        boolean storm = f.contains("thunder");
        boolean rain = f.contains("rain") || f.contains("shower") || f.contains("drizzle") || storm;
        boolean fog = f.contains("fog") || f.contains("haze") || f.contains("smoke");
        boolean partly = f.contains("partly") || f.contains("mostly sunny") || f.contains("mostly clear");
        boolean clear = f.contains("sunny") || f.contains("clear") || partly;
        c.save();
        c.translate(x, y);
        c.scale(s, s);
        line.setStrokeWidth(5);
        line.setColor(look.text);
        line.setStyle(Paint.Style.STROKE);
        if (fog) {
            for (int i = -1; i < 2; i++)
                c.drawLine(-34 + 6 * i, i * 18, 34 + 6 * i, i * 18, line);
        } else if (clear && !snow && !rain) {
            float ox = partly ? 14 : 0, oy = partly ? -12 : 0;
            line.setColor(Look.ORANGE);
            if (night) {
                path.reset();
                path.moveTo(ox + 8, oy - 24);
                path.cubicTo(ox - 34, oy - 20, ox - 30, oy + 28, ox + 12, oy + 24);
                path.cubicTo(ox - 8, oy + 14, ox - 10, oy - 12, ox + 8, oy - 24);
                c.drawPath(path, line);
            } else {
                c.drawCircle(ox, oy, 17, line);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    float dx = (float) Math.cos(a), dy = (float) Math.sin(a);
                    c.drawLine(ox + dx * 27, oy + dy * 27, ox + dx * 36, oy + dy * 36, line);
                }
            }
            if (partly)
                cloud(c, 6);
        } else {
            cloud(c, rain || snow ? -10 : 0);
            line.setColor(storm ? Look.ORANGE : 0xFF378ADD);
            for (int i = -1; i < 2 && (rain || snow); i++) {
                if (snow) {
                    c.drawPoint(i * 18, 24, line);
                    c.drawPoint(i * 18 + 8, 38, line);
                } else
                    c.drawLine(i * 18 + 3, 22, i * 18 - 4, 38, line);
            }
        }
        c.restore();
    }

    private void cloud(Canvas c, float y) {
        path.reset();
        path.moveTo(-28, y + 20);
        path.cubicTo(-46, y + 18, -42, y - 8, -24, y - 6);
        path.cubicTo(-20, y - 28, 14, y - 28, 18, y - 8);
        path.cubicTo(40, y - 10, 42, y + 20, 24, y + 20);
        path.close();
        line.setStyle(Paint.Style.FILL);
        line.setColor(look.paper);
        c.drawPath(path, line);
        line.setStyle(Paint.Style.STROKE);
        line.setColor(look.text);
        c.drawPath(path, line);
    }
}
