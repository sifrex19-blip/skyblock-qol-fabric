package com.skyblockqol.holo.ui;

import com.skyblockqol.SkillTracker;
import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.Util;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.session.SessionTracker;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;

/**
 * At-a-glance dashboard: XP-per-minute bar chart, session totals, system
 * readouts, the current skill's level progress and the session counters.
 */
public final class DashboardPanel extends HoloPanel {
    public DashboardPanel() {
        super(HoloLang.t("panel.dash"), 160, 164);
        setFollowPlayer(false);
        setFollowDistance(2.8F);

        add(new HoloButton(68, -73, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("dash")));

        add(new HoloBarChart(0, -24, 140, 52, () -> SkyblockQolClient.XP_CHART.view()));
        add(new HoloLabel(0, 10, 140, 10, DashboardPanel::avgLine, () -> HoloStyle.ACCENT));
        add(new HoloLabel(0, 24, 140, 10, DashboardPanel::totalLine, () -> HoloStyle.LABEL));
        add(new HoloLabel(0, 38, 140, 10, DashboardPanel::sysLine, () -> HoloStyle.LABEL));

        SkillTracker tracker = SkyblockQolClient.SKILLS;
        add(new HoloProgressBar(0, 52, 126, 7, () -> {
            SkillTracker.Skill sk = tracker.current();
            return sk == null ? 0.0F : (float) sk.progress;
        }));
        add(new HoloLabel(0, 64, 140, 10, DashboardPanel::etaLine, () -> HoloStyle.LABEL));
        add(new HoloLabel(0, 76, 150, 10, DashboardPanel::sessionLine, () -> HoloStyle.ACCENT));
    }

    private static String avgLine() {
        double[] view = SkyblockQolClient.XP_CHART.view();
        double sum = 0;
        int n = 0;
        for (double v : view) {
            if (v > 0) {
                sum += v;
                n++;
            }
        }
        if (n == 0) return "XP/MIN  -";
        return "XP/MIN  " + Util.fmtCompact(sum / n) + " AVG";
    }

    private static String totalLine() {
        double total = 0;
        for (SkillTracker.Skill s : SkyblockQolClient.SKILLS.all()) total += s.gained;
        SkillTracker.Skill cur = SkyblockQolClient.SKILLS.current();
        String rate = cur == null || cur.rate <= 0 ? "-" : Util.fmtCompact(cur.rate) + "/HR";
        return "+" + Util.fmtCompact(total) + " XP   RATE " + rate;
    }

    private static String sysLine() {
        Minecraft mc = Minecraft.getInstance();
        int ping = -1;
        if (mc.getConnection() != null && mc.player != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = info.getLatency();
        }
        return "FPS " + mc.getFps() + (ping >= 0 ? "   PING " + ping + "ms" : "");
    }

    private static String etaLine() {
        SkillTracker.Skill sk = SkyblockQolClient.SKILLS.current();
        if (sk == null) return "NO SKILL DATA YET";
        double eta = sk.etaSeconds();
        String next = eta <= 0 ? "..." : Util.fmtDuration(eta);
        return String.format(Locale.ROOT, "LV %d   NEXT LEVEL %s", sk.level, next);
    }

    private static String sessionLine() {
        SessionTracker s = SkyblockQolClient.SESSION;
        return "SLAYER " + s.slayer + "   FISH " + s.fish + "   SEA " + s.sea;
    }
}
