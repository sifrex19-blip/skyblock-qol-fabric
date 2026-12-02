package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

/**
 * Tab-list roster: every listed online player with live latency, the local
 * player highlighted. Rows are rebuilt only when the roster itself changes.
 */
public final class RosterPanel extends HoloPanel {
    private static final int MAX_ROWS = 10;

    private String signature = "";

    public RosterPanel() {
        super(HoloLang.t("panel.roster"), 150, 180);
        setFollowPlayer(false);
        setFollowDistance(2.8F);
        rebuild();
    }

    @Override
    public void tick(long now) {
        super.tick(now);
        String sig = signature();
        if (!sig.equals(signature)) rebuild();
    }

    /** Sorted name join; iteration order of the collection is not stable. */
    private String signature() {
        List<String> names = new ArrayList<>();
        for (PlayerInfo info : players()) names.add(displayName(info));
        Collections.sort(names);
        return String.join(";", names);
    }

    private static List<PlayerInfo> players() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener connection = mc.getConnection();
        if (connection == null) return List.of();
        return new ArrayList<>(connection.getListedOnlinePlayers());
    }

    private void rebuild() {
        signature = signature();
        clearComponents();

        add(new HoloButton(63, -81, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("roster")));

        Minecraft mc = Minecraft.getInstance();
        List<PlayerInfo> infos = players();
        infos.sort((a, b) -> displayName(a).compareToIgnoreCase(displayName(b)));

        String self = mc.player == null ? "" : mc.player.getName().getString();
        int show = Math.min(infos.size(), MAX_ROWS);
        for (int i = 0; i < show; i++) {
            PlayerInfo info = infos.get(i);
            String display = displayName(info);
            boolean isSelf = display.equals(self);
            float y = -64.0F + i * 13.0F;
            add(new HoloLabel(0, y, 136, 10,
                () -> display + "   " + info.getLatency() + "ms",
                () -> isSelf ? HoloStyle.ACCENT : HoloStyle.LABEL));
        }

        int total = infos.size();
        add(new HoloLabel(0, 70, 136, 10,
            () -> total > MAX_ROWS
                ? total + " ONLINE  (" + (total - MAX_ROWS) + " HIDDEN)"
                : total + " ONLINE",
            () -> HoloStyle.ACCENT));
    }

    private static String displayName(PlayerInfo info) {
        Component tab = info.getTabListDisplayName();
        if (tab != null) return tab.getString();
        return info.getProfile().name();
    }
}
