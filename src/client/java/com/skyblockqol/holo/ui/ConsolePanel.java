package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.config.HoloConfig;

/**
 * Floating control console: timer shortcuts, every panel toggle, theme and
 * profile controls plus the visual settings for the whole holographic
 * interface. Follows the player so it always floats naturally in front of them.
 */
public final class ConsolePanel extends HoloPanel {
    private static final int[] COL_X = {-69, -23, 23, 69};
    private static final int[] ROW_Y = {-56, -40, -24, -8};

    public ConsolePanel() {
        super(HoloLang.t("panel.console"), 190, 156);
        setFollowPlayer(true);
        setFollowDistance(2.4F);
        setFooter(HoloLang.t("console.footer"));

        add(new HoloButton(82, -69, 16, 12, "X", () -> SkyblockQolClient.HOLO.toggleConsole()));

        // row 1: timers + 2D HUD overlay
        grid(0, 0, "btn.5min",
            () -> SkyblockQolClient.TIMERS.add(HoloLang.t("timer.5min"), 5 * 60_000L));
        grid(1, 0, "btn.30min",
            () -> SkyblockQolClient.TIMERS.add(HoloLang.t("timer.30min"), 30 * 60_000L));
        grid(2, 0, "btn.clear", () -> SkyblockQolClient.TIMERS.clear());
        grid(3, 0, "btn.hud",
            () -> SkyblockQolClient.HUD_ENABLED = !SkyblockQolClient.HUD_ENABLED);

        // row 2: main panels
        grid(0, 1, "btn.stats", () -> SkyblockQolClient.HOLO.togglePanel("stats"));
        grid(1, 1, "btn.dash", () -> SkyblockQolClient.HOLO.togglePanel("dash"));
        grid(2, 1, "btn.tasks", () -> SkyblockQolClient.HOLO.togglePanel("tasks"));
        grid(3, 1, "btn.radar", () -> SkyblockQolClient.HOLO.togglePanel("radar"));

        // row 3: world + info panels
        grid(0, 2, "btn.wpts", () -> SkyblockQolClient.HOLO.togglePanel("waypoints"));
        grid(1, 2, "btn.roster", () -> SkyblockQolClient.HOLO.togglePanel("roster"));
        grid(2, 2, "btn.prices", () -> SkyblockQolClient.HOLO.togglePanel("price"));
        grid(3, 2, "btn.perf", () -> SkyblockQolClient.HOLO.togglePanel("perf"));

        // row 4: theme / profile / close
        grid(0, 3, "btn.theme", this::cycleTheme);
        grid(1, 3, "btn.profile", () -> SkyblockQolClient.HOLO.cycleProfile());
        grid(2, 3, "btn.save", this::saveProfile);
        grid(3, 3, "btn.close", () -> SkyblockQolClient.HOLO.toggleConsole());

        // chat rule master switch
        add(new HoloToggle(0, 6, 150, 14, HoloLang.t("btn.chat_rules"),
            () -> SkyblockQolClient.CHAT.enabled,
            enabled -> SkyblockQolClient.CHAT.enabled = enabled));

        // visual settings
        add(new HoloSlider(0, 24, 150, 13, HoloLang.t("btn.opacity"), 0.35F, 1.0F,
            () -> SkyblockQolClient.HOLO.opacity,
            value -> SkyblockQolClient.HOLO.setOpacity((float) value),
            value -> Math.round(value * 100) + "%"));
        add(new HoloSlider(0, 39, 150, 13, HoloLang.t("btn.glow"), 0.0F, 2.0F,
            () -> SkyblockQolClient.HOLO.glow,
            value -> SkyblockQolClient.HOLO.setGlow((float) value),
            value -> String.format("%.1f", value)));
        add(new HoloSlider(0, 54, 150, 13, HoloLang.t("btn.hue"), 0.0F, 360.0F,
            () -> HoloStyle.hue,
            value -> SkyblockQolClient.HOLO.setHue((float) value),
            value -> Math.round(value) + "\u00B0"));
    }

    private void grid(int col, int row, String key, Runnable action) {
        add(new HoloButton(COL_X[col], ROW_Y[row], 42, 13, HoloLang.t(key), action));
    }

    private void cycleTheme() {
        String name = SkyblockQolClient.HOLO.cycleTheme();
        SkyblockQolClient.HOLO.toasts().push(HoloLang.t("toast.theme"), name);
    }

    private void saveProfile() {
        SkyblockQolClient.HOLO.saveProfile();
        HoloConfig config = SkyblockQolClient.CONFIG;
        String name = config.profiles.isEmpty() ? ""
            : config.profiles.get(config.activeProfile % config.profiles.size()).name;
        SkyblockQolClient.HOLO.toasts().push(HoloLang.t("toast.profile_saved"), name);
    }
}
