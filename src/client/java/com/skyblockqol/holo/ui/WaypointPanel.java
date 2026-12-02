package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.config.HoloConfig;
import net.minecraft.client.Minecraft;

/**
 * Saved waypoints with live distance readouts. Rows are rebuilt whenever the
 * waypoint list changes; distances update every frame through suppliers.
 */
public final class WaypointPanel extends HoloPanel {
    private static final int MAX_ROWS = 7;

    private int builtCount = -1;

    public WaypointPanel() {
        super(HoloLang.t("panel.waypoints"), 150, 150);
        setFollowPlayer(false);
        setFollowDistance(2.8F);
        rebuild();
    }

    @Override
    public void tick(long now) {
        super.tick(now);
        if (builtCount != SkyblockQolClient.CONFIG.waypoints.size()) rebuild();
    }

    private void rebuild() {
        clearComponents();
        builtCount = SkyblockQolClient.CONFIG.waypoints.size();

        add(new HoloButton(63, -66, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("waypoints")));

        int i = 0;
        for (HoloConfig.Waypoint wp : SkyblockQolClient.CONFIG.waypoints) {
            if (i >= MAX_ROWS) break;
            float y = -48.0F + i * 14.0F;
            add(new HoloLabel(-12, y, 84, 10, () -> distanceLine(wp), () -> HoloStyle.LABEL));
            add(new HoloButton(46, y, 16, 12, "X",
                () -> {
                    SkyblockQolClient.CONFIG.waypoints.remove(wp);
                    SkyblockQolClient.CONFIG.touch();
                }));
            i++;
        }

        add(new HoloButton(0, 64, 116, 13, HoloLang.t("btn.add"), this::addWaypoint));
    }

    private void addWaypoint() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (SkyblockQolClient.CONFIG.waypoints.size() >= MAX_ROWS) {
            SkyblockQolClient.HOLO.toasts().push(HoloLang.t("toast.waypoints_full"), "");
            return;
        }
        SkyblockQolClient.CONFIG.waypoints.add(new HoloConfig.Waypoint(nextName(),
            mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        SkyblockQolClient.CONFIG.touch();
    }

    /** WP1, WP2, ... skipping numbers already in use. */
    private String nextName() {
        int n = 1;
        for (HoloConfig.Waypoint wp : SkyblockQolClient.CONFIG.waypoints) {
            if (wp.name == null || !wp.name.startsWith("WP")) continue;
            try {
                n = Math.max(n, Integer.parseInt(wp.name.substring(2)) + 1);
            } catch (NumberFormatException ignored) {
            }
        }
        return "WP" + n;
    }

    private static String distanceLine(HoloConfig.Waypoint wp) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return wp.name;
        double dx = mc.player.getX() - wp.x;
        double dy = mc.player.getY() - wp.y;
        double dz = mc.player.getZ() - wp.z;
        int dist = (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
        return wp.name + "  " + dist + "m";
    }
}
