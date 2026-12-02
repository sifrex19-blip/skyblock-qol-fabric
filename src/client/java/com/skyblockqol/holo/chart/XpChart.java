package com.skyblockqol.holo.chart;

import com.skyblockqol.SkillTracker;
import java.util.Arrays;

/** Per-minute buckets of total skill XP gained; newest entry is the
 *  current (partial) minute so the chart always breathes. */
public final class XpChart {
    public static final int BUCKETS = 20;

    private final double[] buckets = new double[BUCKETS];
    private int filled;
    private int write;
    private double pending;
    private double lastTotal = -1;
    private long minuteStart;

    /** Called every client tick with the live skill tracker. */
    public void tick(SkillTracker skills) {
        long now = System.currentTimeMillis();
        double total = 0;
        for (SkillTracker.Skill s : skills.all()) total += s.gained;
        if (lastTotal < 0) {
            lastTotal = total;
            minuteStart = now;
            return;
        }
        double delta = total - lastTotal;
        if (delta > 0) pending += delta;
        lastTotal = total;
        if (now - minuteStart >= 60_000L) {
            buckets[write] = pending;
            write = (write + 1) % BUCKETS;
            if (filled < BUCKETS) filled++;
            pending = 0;
            minuteStart = now;
        }
    }

    /** Forgets history (world join). */
    public void reset() {
        Arrays.fill(buckets, 0);
        filled = 0;
        write = 0;
        pending = 0;
        lastTotal = -1;
    }

    /** Oldest -> newest, with the current partial minute as the last entry. */
    public double[] view() {
        double[] out = new double[filled + 1];
        int start = (write - filled + BUCKETS) % BUCKETS;
        for (int i = 0; i < filled; i++) out[i] = buckets[(start + i) % BUCKETS];
        out[filled] = pending;
        return out;
    }
}
