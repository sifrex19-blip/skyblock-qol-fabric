package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;

/** System health gauge: FPS, frame time, ping, memory and entity count. */
public final class PerfPanel extends HoloPanel {
    public PerfPanel() {
        super(HoloLang.t("panel.perf"), 150, 110);
        setFollowPlayer(false);
        setFollowDistance(2.8F);

        add(new HoloButton(63, -46, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("perf")));

        add(new HoloLabel(0, -26, 140, 10, PerfPanel::fpsLine, () -> HoloStyle.ACCENT));
        add(new HoloLabel(0, -12, 140, 10, PerfPanel::frameLine, () -> HoloStyle.LABEL));
        add(new HoloLabel(0, 2, 140, 10, PerfPanel::pingLine, () -> HoloStyle.LABEL));
        add(new HoloLabel(0, 16, 140, 10, PerfPanel::memLine, () -> HoloStyle.LABEL));
        add(new HoloLabel(0, 30, 140, 10, PerfPanel::entityLine, () -> HoloStyle.LABEL));

        // frame-time gauge: fills towards full as the frame budget (33 ms) is eaten
        add(new HoloProgressBar(0, 44, 126, 7, PerfPanel::frameLoad));
    }

    private static int fps() {
        return Minecraft.getInstance().getFps();
    }

    private static String fpsLine() {
        return "FPS  " + fps();
    }

    private static String frameLine() {
        int f = fps();
        if (f <= 0) return "FRAME  -";
        return String.format(Locale.ROOT, "FRAME  %.1f ms", 1000.0 / f);
    }

    private static String pingLine() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() == null || mc.player == null) return "PING  -";
        PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
        return info == null ? "PING  -" : "PING  " + info.getLatency() + " ms";
    }

    private static String memLine() {
        Runtime rt = Runtime.getRuntime();
        long used = rt.totalMemory() - rt.freeMemory();
        long max = rt.maxMemory();
        int pct = max <= 0 ? 0 : (int) (used * 100 / max);
        return String.format(Locale.ROOT, "MEM  %d%%  %.1f/%.1f GB",
            pct, used / 1.073741824E9, max / 1.073741824E9);
    }

    private static String entityLine() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return "ENTITIES  -";
        int n = 0;
        for (var ignored : mc.level.entitiesForRendering()) n++;
        return "ENTITIES  " + n;
    }

    private static float frameLoad() {
        int f = fps();
        if (f <= 0) return 0.0F;
        return Math.min(1.0F, (float) (1000.0 / f) / 33.3F);
    }
}
