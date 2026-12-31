package tv.eberts.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

// The MIT license covers the code. Ryan’s character designs are excluded. See README.md.
/** One of Ryan's Bobs. He stands on the selected tile and dresses for it. */
final class Bob extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), ink = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private int outfit;

    Bob(Context c) {
        super(c);
        ink.setColor(Look.INK);
        ink.setStyle(Paint.Style.STROKE);
        ink.setStrokeWidth(4);
        ink.setStrokeCap(Paint.Cap.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    void wear(int which) { outfit = which; invalidate(); }

    private void shape(Canvas c, int color) {
        fill.setColor(color);
        c.drawPath(path, fill);
        c.drawPath(path, ink);
        path.reset();
    }

    private void dot(Canvas c, float x, float y, float r, int color) {
        path.addCircle(x, y, r, Path.Direction.CW);
        shape(c, color);
    }

    @Override protected void onDraw(Canvas c) {
        c.scale(getWidth() / 120f, getHeight() / 124f);
        if (outfit == 0) { path.moveTo(20, 64); path.cubicTo(20, 18, 100, 18, 100, 64); ink.setColor(0xFF8A8A86); c.drawPath(path, ink); ink.setColor(Look.INK); path.reset(); }
        if (outfit == 4) { dot(c, 28, 34, 17, 0xFF444444); dot(c, 92, 34, 17, 0xFF444444); }
        if (outfit == 5) for (int x = 32; x <= 72; x += 40) { path.addRoundRect(x, 4, x + 16, 52, 8, 8, Path.Direction.CW); shape(c, 0xFFF4C0D1); }
        path.addRoundRect(22, 44, 98, 120, 2, 2, Path.Direction.CW);
        shape(c, 0xFFFFFFFF);
        fill.setColor(0xFF1B1B1D);
        c.drawCircle(43, 70, 5, fill);
        c.drawCircle(77, 70, 5, fill);
        path.moveTo(44, 94);
        if (outfit == 0 || outfit == 2 || outfit > 5) path.lineTo(76, 94);
        else path.quadTo(60, outfit >= 5 || outfit == 3 ? 112 : 106, 76, 94);
        if (outfit == 3) { path.close(); shape(c, 0xFF1B1B1D); } else { c.drawPath(path, ink); path.reset(); }
        if (outfit == 0) { dot(c, 20, 72, 11, 0xFF378ADD); dot(c, 100, 72, 11, 0xFF378ADD); }
        if (outfit == 1) { path.moveTo(20, 44); path.cubicTo(20, 14, 100, 14, 100, 44); path.close(); shape(c, 0xFFE24B4A); dot(c, 60, 28, 7, 0xFFFAC775); }
        if (outfit == 2) { path.moveTo(24, 44); path.lineTo(24, 14); path.lineTo(42, 30); path.lineTo(60, 10); path.lineTo(78, 30); path.lineTo(96, 14); path.lineTo(96, 44); path.close(); shape(c, 0xFFEF9F27); }
        if (outfit == 3) { path.addRect(22, 30, 98, 44, Path.Direction.CW); path.addRect(98, 36, 116, 44, Path.Direction.CW); shape(c, 0xFFD85A30); }
    }
}
