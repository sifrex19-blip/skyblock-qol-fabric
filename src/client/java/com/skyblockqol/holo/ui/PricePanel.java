package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.Util;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.price.PriceService;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/**
 * Bazaar prices for the nine hotbar stacks, read live from
 * {@link PriceService}. Without an API key every price simply stays blank.
 */
public final class PricePanel extends HoloPanel {
    private static final int SLOTS = 9;

    public PricePanel() {
        super(HoloLang.t("panel.price"), 150, 190);
        setFollowPlayer(false);
        setFollowDistance(2.8F);

        add(new HoloButton(63, -86, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("price")));
        add(new HoloLabel(0, -70, 140, 10, PricePanel::statusLine, () -> HoloStyle.ACCENT));
        add(new HoloButton(0, -56, 116, 13, HoloLang.t("btn.refresh"),
            () -> PriceService.refresh(true)));

        for (int i = 0; i < SLOTS; i++) {
            int slot = i;
            float y = -38.0F + i * 13.0F;
            add(new HoloLabel(-16, y, 78, 10, () -> nameLine(slot), () -> HoloStyle.LABEL));
            add(new HoloLabel(46, y, 50, 10, () -> priceLine(slot), () -> HoloStyle.ACCENT));
        }

        add(new HoloLabel(0, 84, 140, 10,
            () -> HoloLang.t("price.footnote"), () -> HoloStyle.LABEL));
    }

    private static String statusLine() {
        return switch (PriceService.status()) {
            case NO_KEY -> HoloLang.t("price.no_key");
            case FETCHING -> HoloLang.t("price.fetching");
            case ERROR -> HoloLang.t("price.error") + " " + PriceService.detail();
            case OK -> HoloLang.t("price.updated") + " " + PriceService.updatedLabel();
            case IDLE -> HoloLang.t("price.idle");
        };
    }

    private static String nameLine(int slot) {
        ItemStack stack = stackAt(slot);
        if (stack == null || stack.isEmpty()) return "";
        String name = stack.getHoverName().getString();
        if (name.length() > 15) name = name.substring(0, 14) + "...";
        return name;
    }

    private static String priceLine(int slot) {
        double[] price = PriceService.lookup(PriceService.idOf(stackAt(slot)));
        if (price == null) return "";
        return Util.fmtCompact(price[0]);
    }

    private static ItemStack stackAt(int slot) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;
        return mc.player.getInventory().getItem(slot);
    }
}
