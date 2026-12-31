package tv.eberts.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.text.TextPaint;
import android.view.View;

/** An app on the page. A null picture draws a plain text button. */
final class Tile extends View {
    final String name;
    private String note;
    private Drawable art;
    Look look = Look.NIGHT;
    private final boolean small;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);

    Tile(Context c, String name, String note, boolean small) {
        super(c);
        this.name = name;
        this.small = small;
        setContent(note, null);
        setFocusable(true);
        setClickable(true);
        setDefaultFocusHighlightEnabled(false);
        text.setTypeface(Look.HAND);
        text.setTextAlign(Paint.Align.CENTER);
    }

    void setContent(String note, Drawable art) {
        this.note = note;
        this.art = art;
        setContentDescription(note == null ? name : name + ", " + note);
        invalidate();
    }

    @Override protected void onFocusChanged(boolean on, int dir, android.graphics.Rect from) {
        super.onFocusChanged(on, dir, from);
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), u = getResources().getDisplayMetrics().widthPixels / 1920f;
        float b = (isFocused() ? 8 : small ? 0 : 4) * u, r = 8 * u;
        if (!small || isFocused()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(look.card);
            c.drawRoundRect(b / 2, b / 2, w - b / 2, h - b / 2, r, r, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(b);
            paint.setColor(isFocused() ? Look.ORANGE : look.edge);
            c.drawRoundRect(b / 2, b / 2, w - b / 2, h - b / 2, r, r, paint);
        }
        if (small) {
            text.setColor(isFocused() ? look.text : look.dim);
            text.setTextSize(28 * u);
            c.drawText(name, w / 2, h / 2 + 10 * u, text);
            return;
        }
        float mid = h * (note == null ? .40f : .34f), tall = (note == null ? 150 : 118) * u;
        if (art != null) {
            float aw = Math.min(w - 40 * u, 300 * u), ah = aw * art.getIntrinsicHeight() / Math.max(1, art.getIntrinsicWidth());
            if (ah > tall) { aw *= tall / ah; ah = tall; }
            art.setBounds((int) ((w - aw) / 2), (int) (mid - ah / 2), (int) ((w + aw) / 2), (int) (mid + ah / 2));
            art.draw(c);
        }
        text.setColor(look.text);
        text.setTextSize(38 * u);
        while (text.measureText(name) > w - 24 * u && text.getTextSize() > 26 * u) text.setTextSize(text.getTextSize() - 1);
        c.drawText(name, w / 2, h - (note == null ? 38 : 66) * u, text);
        if (note != null) {
            text.setColor(look.soft);
            text.setTextSize(30 * u);
            c.drawText(note, w / 2, h - 26 * u, text);
        }
    }
}
