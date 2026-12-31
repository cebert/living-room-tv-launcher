package tv.eberts.home;

import android.graphics.Typeface;

/** Dark notebook paper, day and night. */
final class Look {
    static final int ORANGE = 0xFFFF8C26, INK = 0xFF26262A;
    static final Typeface HAND = Typeface.create("casual", Typeface.NORMAL);
    static final Look NIGHT = new Look(0xFF1D1A17, 0xFF2B2723, 0xFF6B2F22, 0xFFF7F1E6, 0xFFC9BDA9, 0xFF9A8F7F, 0xFF2A2622, 0xFF6A6055);

    final int paper, rule, margin, text, soft, dim, card, edge;

    private Look(int paper, int rule, int margin, int text, int soft, int dim, int card, int edge) {
        this.paper = paper; this.rule = rule; this.margin = margin; this.text = text;
        this.soft = soft; this.dim = dim; this.card = card; this.edge = edge;
    }
}
