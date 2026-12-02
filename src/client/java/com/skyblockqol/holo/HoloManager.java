package com.skyblockqol.holo;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.config.HoloConfig;
import com.skyblockqol.holo.toast.ToastManager;
import com.skyblockqol.holo.ui.ConsolePanel;
import com.skyblockqol.holo.ui.HoloComponent;
import com.skyblockqol.holo.ui.HoloPanel;
import com.skyblockqol.holo.ui.StatsPanel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Owns every floating panel plus the crosshair interaction loop.
 *
 * <p>The manager is the only place where input (clicks, drags, hover) meets the
 * UI logic; rendering lives in {@link com.skyblockqol.holo.render.HoloRenderer}
 * and geometry maths in {@link HoloRaycast}. Everything here is client side and
 * sends no packets, so it behaves identically in multiplayer.</p>
 */
public final class HoloManager {
    /** Panel opacity driven by the console slider. */
    public float opacity = 0.9F;
    /** Glow intensity driven by the console slider (0..2). */
    public float glow = 1.0F;

    private final ToastManager toasts = new ToastManager();
    private final Map<String, Supplier<HoloPanel>> factories = new LinkedHashMap<>();
    private final Map<String, HoloPanel> instances = new LinkedHashMap<>();
    private final List<HoloPanel> panels = new ArrayList<>();
    private ConsolePanel console;
    private HoloComponent dragging;

    // world-panel opening slots around the console (lateral, lift)
    private static final float[] SLOT_LAT = {2.6F, -2.6F, 0.0F, 0.0F};
    private static final float[] SLOT_LIFT = {0.0F, 0.0F, 2.4F, -2.4F};

    public ToastManager toasts() {
        return toasts;
    }

    public List<HoloPanel> panels() {
        return Collections.unmodifiableList(panels);
    }

    /** Visible panels ordered far-to-front for correct translucent blending. */
    public List<HoloPanel> renderList(Vec3 camera) {
        List<HoloPanel> out = new ArrayList<>(panels.size());
        for (HoloPanel panel : panels) {
            if (panel.shouldRender()) out.add(panel);
        }
        if (out.size() > 1) {
            out.sort((a, b) -> Double.compare(b.distanceSq(camera), a.distanceSq(camera)));
        }
        return out;
    }

    // ------------------------------------------------------------------- tick

    public void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        toasts.tick(now);

        if (mc.player == null) {
            releaseDrag();
            for (HoloPanel panel : panels) panel.tick(now);
            return;
        }

        // Move follow-panels first so the raycast sees fresh positions.
        for (HoloPanel panel : panels) {
            if (panel.followPlayer()) {
                panel.placeInFrontOf(mc.player, panel.followDistance());
            }
            panel.tick(now);
            for (HoloComponent component : panel.components()) component.setHovered(false);
        }

        HoloRaycast.Hit hit = pick(mc);
        if (hit != null && hit.component() != null) hit.component().setHovered(true);

        if (dragging != null) {
            if (!mc.options.keyAttack.isDown()) {
                releaseDrag();
            } else if (hit != null && hit.component() == dragging) {
                dragging.onDrag(hit.localX(), hit.localY());
            }
        }
    }

    private void releaseDrag() {
        if (dragging != null) {
            dragging.onRelease();
            dragging = null;
        }
    }

    // ------------------------------------------------------------- interaction

    /**
     * Resolves the crosshair target, but only when the panel is closer than
     * whatever the vanilla raycast found - that way walking right up to a block
     * still lets you mine through a floating panel.
     */
    public HoloRaycast.Hit pick(Minecraft mc) {
        if (mc.player == null || mc.gui.screen() != null) return null;
        Vec3 eye = mc.gameRenderer.mainCamera().position();
        HoloRaycast.Hit hit = HoloRaycast.pick(panels, eye, mc.player.getViewVector(1.0F), System.currentTimeMillis());
        if (hit == null) return null;

        HitResult world = mc.hitResult;
        if (world != null && world.getType() != HitResult.Type.MISS
            && eye.distanceTo(world.getLocation()) <= hit.distance()) {
            return null;
        }
        return hit;
    }

    /**
     * Called from the input mixin when the player left/right clicks.
     *
     * @return {@code true} when a panel took the click and the world action
     *         (attack/use) must be suppressed
     */
    public boolean tryClick(Minecraft mc, boolean primary) {
        HoloRaycast.Hit hit = pick(mc);
        if (hit == null) return false;
        HoloComponent component = hit.component();
        if (component != null && component.onClick(hit.localX(), hit.localY())
            && primary && component.wantsDrag()) {
            dragging = component;
        }
        return true;
    }

    /** {@code true} while a panel should swallow the held attack action. */
    public boolean isPanelTargeted(Minecraft mc) {
        if (dragging != null) return true;
        return pick(mc) != null;
    }

    // ---------------------------------------------------------------- panels

    /** Registers a lazily-created panel under a stable config id. */
    public void register(String id, Supplier<HoloPanel> factory) {
        factories.put(id, factory);
    }

    public boolean isOpen(String id) {
        HoloPanel p = instances.get(id);
        return p != null && p.isOpenOrOpening();
    }

    /** Opens/closes a registered panel; returns its new open state. */
    public boolean togglePanel(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !factories.containsKey(id)) return false;
        HoloPanel panel = instances.computeIfAbsent(id, key -> {
            HoloPanel created = factories.get(key).get();
            panels.add(created);
            return created;
        });
        long now = System.currentTimeMillis();
        if (panel.isOpenOrOpening()) {
            panel.close(now);
        } else {
            placeWorld(panel, mc);
            panel.open(now);
        }
        syncOpenPanels();
        return panel.isOpenOrOpening();
    }

    public void setOpenPanel(String id, boolean open) {
        if (open == isOpen(id)) return;
        togglePanel(id);
    }

    /** Picks a free slot around the console so panels never stack. */
    private void placeWorld(HoloPanel panel, Minecraft mc) {
        int others = 0;
        for (HoloPanel p : instances.values()) {
            if (p != panel && p.isOpenOrOpening()) others++;
        }
        int slot = others % SLOT_LAT.length;
        panel.placeInFrontOf(mc.player, panel.followDistance(),
            SLOT_LAT[slot], SLOT_LIFT[slot]);
    }

    public void toggleConsole() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (console == null) {
            console = new ConsolePanel();
            panels.add(console);
        }
        long now = System.currentTimeMillis();
        if (console.isOpenOrOpening()) {
            console.close(now);
        } else {
            console.placeInFrontOf(mc.player, console.followDistance());
            console.open(now);
        }
        syncOpenPanels();
    }

    /** Stats panel kept as a named shortcut for the keybind. */
    public void toggleStats() {
        togglePanel("stats");
    }

    // ------------------------------------------------------------- persistence

    private void syncOpenPanels() {
        SkyblockQolClient.CONFIG.openPanels = openPanelIds();
        SkyblockQolClient.CONFIG.touch();
    }

    private List<String> openPanelIds() {
        List<String> ids = new ArrayList<>();
        if (console != null && console.isOpenOrOpening()) ids.add("console");
        for (Map.Entry<String, HoloPanel> e : instances.entrySet()) {
            if (e.getValue().isOpenOrOpening()) ids.add(e.getKey());
        }
        return ids;
    }

    /** Remembers open panels, then closes everything (world leave). */
    public void closeAll() {
        syncOpenPanels();
        long now = System.currentTimeMillis();
        for (HoloPanel panel : panels) {
            if (panel.isOpenOrOpening()) panel.close(now);
        }
        releaseDrag();
    }

    /** Re-opens the panels recorded in the config (world join). */
    public void restoreOpenPanels() {
        for (String id : new ArrayList<>(SkyblockQolClient.CONFIG.openPanels)) {
            if ("console".equals(id)) {
                if (console == null || !console.isOpenOrOpening()) toggleConsole();
            } else if (factories.containsKey(id) && !isOpen(id)) {
                togglePanel(id);
            }
        }
    }

    // ------------------------------------------------------- visual settings

    public void setOpacity(float value) {
        opacity = value;
        SkyblockQolClient.CONFIG.opacity = value;
        SkyblockQolClient.CONFIG.touch();
    }

    public void setGlow(float value) {
        glow = value;
        SkyblockQolClient.CONFIG.glow = value;
        SkyblockQolClient.CONFIG.touch();
    }

    public void setHue(float value) {
        HoloStyle.applyHue(value);
        SkyblockQolClient.CONFIG.hue = HoloStyle.hue;
        SkyblockQolClient.CONFIG.touch();
    }

    /** Cycles the theme presets; returns the new preset name. */
    public String cycleTheme() {
        String name = HoloStyle.cycleTheme();
        SkyblockQolClient.CONFIG.theme = name;
        SkyblockQolClient.CONFIG.hue = HoloStyle.hue;
        SkyblockQolClient.CONFIG.touch();
        return name;
    }

    /** Applies the active profile to the live interface. */
    public void applyProfile() {
        HoloConfig c = SkyblockQolClient.CONFIG;
        if (c.profiles.isEmpty()) return;
        HoloConfig.Profile p = c.profiles.get(c.activeProfile % c.profiles.size());
        setOpacity(p.opacity);
        setGlow(p.glow);
        HoloStyle.theme = p.theme;
        setHue(p.hue);
        SkyblockQolClient.HUD_ENABLED = p.hud;
        SkyblockQolClient.CHAT.enabled = p.chat;
        for (String id : factories.keySet()) {
            setOpenPanel(id, p.openPanels.contains(id));
        }
        c.touch();
    }

    /** Saves the current settings into the active profile. */
    public void saveProfile() {
        HoloConfig c = SkyblockQolClient.CONFIG;
        if (c.profiles.isEmpty()) return;
        HoloConfig.Profile p = c.profiles.get(c.activeProfile % c.profiles.size());
        p.theme = HoloStyle.theme;
        p.hue = HoloStyle.hue;
        p.opacity = opacity;
        p.glow = glow;
        p.hud = SkyblockQolClient.HUD_ENABLED;
        p.chat = SkyblockQolClient.CHAT.enabled;
        p.openPanels = new ArrayList<>();
        for (String id : openPanelIds()) {
            if (!"console".equals(id)) p.openPanels.add(id);
        }
        c.touch();
    }

    /** Advances to the next profile, applies it and toasts its name. */
    public void cycleProfile() {
        HoloConfig c = SkyblockQolClient.CONFIG;
        if (c.profiles.isEmpty()) return;
        c.activeProfile = (c.activeProfile + 1) % c.profiles.size();
        c.touch();
        applyProfile();
        toasts.push(HoloLang.t("toast.profile"),
            c.profiles.get(c.activeProfile).name);
    }
}
