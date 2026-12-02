package com.skyblockqol.config;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.price.PriceService;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Mod Menu settings screen: the same visual settings as the in-world console,
 * plus the optional Hypixel API key. All changes apply live and persist to
 * config/skyblock-qol.json.
 */
public final class HoloConfigScreen extends Screen {
    private final Screen parent;
    private EditBox apiKey;

    public HoloConfigScreen(Screen parent) {
        super(Component.literal("Skyblock QoL"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = 32;

        addRenderableWidget(Button.builder(
                Component.literal(HoloLang.t("settings.theme", HoloStyle.theme)), b -> {
                    SkyblockQolClient.HOLO.cycleTheme();
                    b.setMessage(Component.literal(
                        HoloLang.t("settings.theme", HoloStyle.theme)));
                })
            .bounds(cx - 100, y, 200, 20).build());
        y += 22;

        addRenderableWidget(new Slider(cx - 100, y, "opacity"));
        y += 22;
        addRenderableWidget(new Slider(cx - 100, y, "glow"));
        y += 22;
        addRenderableWidget(new Slider(cx - 100, y, "hue"));
        y += 22;

        addRenderableWidget(Button.builder(chatLabel(), b -> {
                SkyblockQolClient.CHAT.enabled = !SkyblockQolClient.CHAT.enabled;
                SkyblockQolClient.CONFIG.chatRulesEnabled = SkyblockQolClient.CHAT.enabled;
                SkyblockQolClient.CONFIG.touch();
                b.setMessage(chatLabel());
            }).bounds(cx - 100, y, 200, 20).build());
        y += 22;

        addRenderableWidget(Button.builder(hudLabel(), b -> {
                SkyblockQolClient.HUD_ENABLED = !SkyblockQolClient.HUD_ENABLED;
                SkyblockQolClient.CONFIG.hudEnabled = SkyblockQolClient.HUD_ENABLED;
                SkyblockQolClient.CONFIG.touch();
                b.setMessage(hudLabel());
            }).bounds(cx - 100, y, 200, 20).build());
        y += 34;

        apiKey = new EditBox(this.font, cx - 100, y, 152, 20,
            Component.literal("Hypixel API key"));
        apiKey.setMaxLength(128);
        apiKey.setValue(SkyblockQolClient.CONFIG.hypixelApiKey);
        addRenderableWidget(apiKey);
        addRenderableWidget(Button.builder(
                Component.literal(HoloLang.t("settings.save")), b -> saveKey())
            .bounds(cx + 58, y, 42, 20).build());
        y += 26;

        addRenderableWidget(Button.builder(
                Component.literal(HoloLang.t("settings.done")), b -> this.onClose())
            .bounds(cx - 50, y, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY,
                                   float partialTick) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTick);
        extractor.centeredText(this.font, "SKYBLOCK QOL", this.width / 2, 14, 0xFFE0F6FF);
        extractor.text(this.font, HoloLang.t("settings.apikey"),
            this.width / 2 - 100, 168, 0xFF9AB4CC);
    }

    @Override
    public void onClose() {
        saveKey();
        this.minecraft.setScreenAndShow(parent);
    }

    private void saveKey() {
        String value = apiKey == null ? "" : apiKey.getValue().trim();
        SkyblockQolClient.CONFIG.hypixelApiKey = value;
        SkyblockQolClient.CONFIG.touch();
        SkyblockQolClient.CONFIG.save();
        if (!value.isEmpty()) PriceService.refresh(true);
    }

    private static Component chatLabel() {
        return Component.literal(HoloLang.t("settings.chat",
            HoloLang.t(SkyblockQolClient.CHAT.enabled ? "settings.on" : "settings.off")));
    }

    private static Component hudLabel() {
        return Component.literal(HoloLang.t("settings.hud",
            HoloLang.t(SkyblockQolClient.HUD_ENABLED ? "settings.on" : "settings.off")));
    }

    /** Slider over the three live visual settings (opacity / glow / hue). */
    private final class Slider extends AbstractSliderButton {
        private final String kind;

        Slider(int x, int y, String kind) {
            super(x, y, 200, 20, Component.literal(""), initial(kind));
            this.kind = kind;
            updateMessage();
        }

        private static double initial(String kind) {
            double v = switch (kind) {
                case "opacity" -> (SkyblockQolClient.HOLO.opacity - 0.35) / 0.65;
                case "glow" -> SkyblockQolClient.HOLO.glow / 2.0;
                default -> HoloStyle.hue / 360.0;
            };
            return Math.min(1.0, Math.max(0.0, v));
        }

        private double current() {
            return switch (kind) {
                case "opacity" -> 0.35 + value * 0.65;
                case "glow" -> value * 2.0;
                default -> value * 360.0;
            };
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(switch (kind) {
                case "opacity" -> HoloLang.t("settings.opacity", Math.round(current() * 100));
                case "glow" -> HoloLang.t("settings.glow",
                    String.format("%.1f", current()));
                default -> HoloLang.t("settings.hue", Math.round(current()));
            }));
        }

        @Override
        protected void applyValue() {
            double v = current();
            switch (kind) {
                case "opacity" -> SkyblockQolClient.HOLO.setOpacity((float) v);
                case "glow" -> SkyblockQolClient.HOLO.setGlow((float) v);
                default -> SkyblockQolClient.HOLO.setHue((float) v);
            }
        }
    }
}
