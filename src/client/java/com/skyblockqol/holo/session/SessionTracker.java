package com.skyblockqol.holo.session;

import com.skyblockqol.SkillTracker;
import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.Util;
import com.skyblockqol.holo.config.HoloConfig;
import java.util.Locale;

/**
 * Counters for the current play session: slayer kills, fishing catches and
 * sea creatures - parsed from chat lines with plain string matching, entirely
 * client side. Totals are persisted on world leave so the next join can show
 * a summary toast.
 */
public final class SessionTracker {
    public int slayer;
    public int fish;
    public int sea;

    private long startedAt = System.currentTimeMillis();
    private double xpBase = -1;

    /** Called on world join; forgets the previous world's counters. */
    public void start() {
        slayer = 0;
        fish = 0;
        sea = 0;
        startedAt = System.currentTimeMillis();
        xpBase = -1;
    }

    /** Feed every non-overlay chat line here. */
    public void onChat(String raw) {
        String text = Util.stripCodes(raw).toLowerCase(Locale.ROOT);
        if (text.contains("slayer quest complete")) slayer++;
        if (text.contains("sea creature")) {
            sea++;
        } else if (text.contains("caught a")) {
            fish++;
        }
    }

    /** Skill XP earned since {@link #start()}. */
    public double sessionXp() {
        double total = 0;
        for (SkillTracker.Skill s : SkyblockQolClient.SKILLS.all()) total += s.gained;
        if (xpBase < 0) xpBase = total;
        return Math.max(0, total - xpBase);
    }

    public long elapsedMs() {
        return System.currentTimeMillis() - startedAt;
    }

    /** Writes the summary the join toast will later read (world leave). */
    public void persist() {
        HoloConfig.SessionStat stat = SkyblockQolClient.CONFIG.lastSession;
        stat.xp = sessionXp();
        stat.ms = elapsedMs();
        stat.at = System.currentTimeMillis();
        stat.slayer = slayer;
        stat.fish = fish;
        stat.sea = sea;
        SkyblockQolClient.CONFIG.touch();
    }

    /** One-line summary of a stored session, for the join toast body. */
    public static String summary(HoloConfig.SessionStat stat) {
        if (stat == null) return "";
        StringBuilder sb = new StringBuilder();
        sb.append(Util.fmtDuration(stat.ms / 1000.0));
        if (stat.xp > 0) sb.append("  +").append(Util.fmtCompact(stat.xp)).append(" XP");
        if (stat.slayer > 0) sb.append("  SLAYER ").append(stat.slayer);
        if (stat.fish > 0) sb.append("  FISH ").append(stat.fish);
        if (stat.sea > 0) sb.append("  SEA ").append(stat.sea);
        return sb.toString().trim();
    }
}
