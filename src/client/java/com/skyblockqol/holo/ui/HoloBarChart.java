package com.skyblockqol.holo.ui;

import com.skyblockqol.holo.HoloDraw;
import com.skyblockqol.holo.HoloFrame;
import com.skyblockqol.holo.HoloStyle;
import java.util.function.Supplier;

/** Vertical bar chart (XP per minute) drawn in panel space. */
public final class HoloBarChart extends HoloComponent {
    private final Supplier<double[]> values;

    public HoloBarChart(float x, float y, float width, float height, Supplier<double[]> values) {
        super(x, y, width, height);
        this.values = values;
    }

    @Override
    public void render(HoloDraw d, HoloFrame f) {
        double[] v = values.get();
        if (v == null || v.length == 0) return;
        float a = f.alpha();
        float w = width();
        float h = height();
        float half = frontZ();
        double max = 1.0;
        for (double x : v) max = Math.max(max, x);

        // baseline groove
        d.fill(x(), y() + h * 0.5F, w, 1.2F, half, 0.6F,
            HoloStyle.alpha(HoloStyle.GROOVE, a));

        float slot = w / v.length;
        float barW = Math.max(1.5F, slot - 1.5F);
        for (int i = 0; i < v.length; i++) {
            float bh = (float) (v[i] / max) * (h - 1.5F);
            if (bh < 0.5F) continue;
            float cx = x() - w * 0.5F + slot * i + slot * 0.5F;
            float t = v.length > 1 ? i / (float) (v.length - 1) : 1.0F;
            int col = HoloStyle.mix(HoloStyle.FILL_DIM, HoloStyle.FILL, t);
            d.fill(cx, y() + h * 0.5F - bh * 0.5F, barW, bh, half + 0.2F, 1.5F,
                HoloStyle.alpha(col, a));
        }
    }
}
