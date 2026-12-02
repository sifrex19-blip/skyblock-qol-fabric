package com.skyblockqol;

import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloManager;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.chart.XpChart;
import com.skyblockqol.holo.config.HoloConfig;
import com.skyblockqol.holo.price.PriceService;
import com.skyblockqol.holo.render.HoloRenderer;
import com.skyblockqol.holo.session.SessionTracker;
import com.skyblockqol.holo.ui.DashboardPanel;
import com.skyblockqol.holo.ui.PerfPanel;
import com.skyblockqol.holo.ui.PricePanel;
import com.skyblockqol.holo.ui.RadarPanel;
import com.skyblockqol.holo.ui.RosterPanel;
import com.skyblockqol.holo.ui.StatsPanel;
import com.skyblockqol.holo.ui.TaskPanel;
import com.skyblockqol.holo.ui.WaypointPanel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SkyblockQolClient implements ClientModInitializer {
    public static final SkillTracker SKILLS = new SkillTracker();
    public static final TimerBoard TIMERS = new TimerBoard();
    public static final ChatRules CHAT = new ChatRules();
    /** Persisted user configuration (config/skyblock-qol.json). */
    public static final HoloConfig CONFIG = HoloConfig.load();
    /** Floating holographic interface manager (3D world panels). */
    public static final HoloManager HOLO = new HoloManager();
    /** Session counters (slayer / fishing / sea creatures). */
    public static final SessionTracker SESSION = new SessionTracker();
    /** Per-minute XP buckets for the dashboard chart. */
    public static final XpChart XP_CHART = new XpChart();
    /** Whether the classic 2D skill HUD overlay is drawn. */
    public static boolean HUD_ENABLED = true;

    private static KeyMapping keyConsole;
    private static KeyMapping keyStats;
    private static boolean wasInWorld;
    private static long tickCounter;
    private static long lastSaveAt;

    @Override
    public void onInitializeClient() {
        // Apply persisted visual settings before anything renders.
        HOLO.opacity = CONFIG.opacity;
        HOLO.glow = CONFIG.glow;
        HoloStyle.theme = CONFIG.theme;
        HoloStyle.applyHue(CONFIG.hue);
        HUD_ENABLED = CONFIG.hudEnabled;
        CHAT.enabled = CONFIG.chatRulesEnabled;

        CHAT.addRule("sea creature");
        CHAT.addRule("slayer");

        // Panel registry: stable id -> lazily created panel.
        HOLO.register("stats", StatsPanel::new);
        HOLO.register("dash", DashboardPanel::new);
        HOLO.register("tasks", TaskPanel::new);
        HOLO.register("radar", RadarPanel::new);
        HOLO.register("waypoints", WaypointPanel::new);
        HOLO.register("roster", RosterPanel::new);
        HOLO.register("price", PricePanel::new);
        HOLO.register("perf", PerfPanel::new);

        // Holographic interface keybinds (GLFW key codes: H = 72, O = 79).
        KeyMapping.Category category = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath("skyblockqol", "holo"));
        keyConsole = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.skyblockqol.holo_console", 72, category));
        keyStats = KeyMappingHelper.registerKeyMapping(
            new KeyMapping("key.skyblockqol.holo_stats", 79, category));

        // Tooltip enrichment with live bazaar prices (after a successful fetch).
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            double[] price = PriceService.lookup(PriceService.idOf(stack));
            if (price == null) return;
            lines.add(Component.literal(HoloLang.t("tooltip.bazaar",
                Util.fmtCompact(price[0]), Util.fmtCompact(price[1]))));
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TIMERS.tick();
            HOLO.tick(client);
            while (keyConsole.consumeClick()) HOLO.toggleConsole();
            while (keyStats.consumeClick()) HOLO.toggleStats();

            boolean inWorld = client.player != null;
            if (inWorld && !wasInWorld) onJoin();
            else if (!inWorld && wasInWorld) onLeave();
            wasInWorld = inWorld;

            if (inWorld) {
                if (tickCounter % 100 == 0) CONFIG.tickChecklist();
                XP_CHART.tick(SKILLS);
                if (HOLO.isOpen("price")) PriceService.refresh(false);
            }
            tickCounter++;

            // Debounced persistence of anything the UI changed.
            long now = System.currentTimeMillis();
            if (CONFIG.dirty && now - lastSaveAt > 5_000L) {
                CONFIG.hudEnabled = HUD_ENABLED;
                CONFIG.chatRulesEnabled = CHAT.enabled;
                CONFIG.save();
                lastSaveAt = now;
            }
        });

        // World-space panel rendering (surfaces + labels are submitted as geometry).
        HoloRenderer.register();
    }

    /** World join: reset trackers, restore panels, show the session summary. */
    private static void onJoin() {
        CONFIG.tickChecklist();
        XP_CHART.reset();
        SESSION.start();
        for (ChatRules.Rule rule : CHAT.all()) rule.count = 0;
        HOLO.restoreOpenPanels();

        if (CONFIG.lastSession != null && CONFIG.lastSession.ms > 60_000L) {
            HOLO.toasts().push(HoloLang.t("toast.session"),
                SessionTracker.summary(CONFIG.lastSession));
        }
    }

    /** World leave: remember open panels + counters, close everything, save. */
    private static void onLeave() {
        SESSION.persist();
        HOLO.closeAll();
        CONFIG.hudEnabled = HUD_ENABLED;
        CONFIG.chatRulesEnabled = CHAT.enabled;
        CONFIG.save();
        lastSaveAt = System.currentTimeMillis();
    }
}
