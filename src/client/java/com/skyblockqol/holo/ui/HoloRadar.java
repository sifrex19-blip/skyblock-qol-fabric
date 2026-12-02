package com.skyblockqol.holo.ui;

import com.skyblockqol.holo.HoloDraw;
import com.skyblockqol.holo.HoloFrame;
import com.skyblockqol.holo.HoloStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

/** Heading-up mini radar: nearby entities drawn as pips on a circular field. */
public final class HoloRadar extends HoloComponent {
    private static final float RANGE = 32.0F;
    private static final int MAX_PIPS = 48;

    public HoloRadar(float x, float y, float width, float height) {
        super(x, y, width, height);
    }

    @Override
    public void render(HoloDraw d, HoloFrame f) {
        Minecraft mc = Minecraft.getInstance();
        float a = f.alpha();
        float w = width();
        float h = height();
        float min = Math.min(w, h);
        float radius = min * 0.5F - 1.5F;
        float half = frontZ();

        // circular field, inner ring and cross hairs
        d.fill(x(), y(), w, h, half, min * 0.5F, HoloStyle.alpha(HoloStyle.GLASS, a * 0.85F));
        d.outline(x(), y(), w, h, min * 0.5F, half + 0.3F, 1.3F,
            HoloStyle.alpha(HoloStyle.FRAME, a * 0.8F));
        d.outline(x(), y(), w * 0.55F, h * 0.55F, min * 0.275F, half + 0.2F, 0.7F,
            HoloStyle.alpha(HoloStyle.FRAME, a * 0.3F));
        d.fill(x(), y(), w * 0.84F, 0.8F, half + 0.2F, 0.4F,
            HoloStyle.alpha(HoloStyle.FRAME, a * 0.25F));
        d.fill(x(), y(), 0.8F, h * 0.84F, half + 0.2F, 0.4F,
            HoloStyle.alpha(HoloStyle.FRAME, a * 0.25F));
        // heading marker: top of the circle is where the player looks
        d.fill(x(), y() - radius + 3.0F, 6.0F, 6.0F, half + 0.6F, 3.0F,
            HoloStyle.alpha(HoloStyle.ACCENT, a));

        if (mc.player == null || mc.level == null) return;

        double rad = Math.toRadians(mc.player.getYRot());
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        int drawn = 0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || e.isRemoved()) continue;
            if (!(e instanceof LivingEntity) && !(e instanceof ItemEntity)) continue;
            double dx = e.getX() - mc.player.getX();
            double dz = e.getZ() - mc.player.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq > RANGE * RANGE) continue;
            // heading-up rotation: forward = look dir, right = player's right hand
            double fwd = -dx * sin + dz * cos;
            double rgt = -(dx * cos + dz * sin);
            float px = x() + (float) (rgt / RANGE * radius);
            float py = y() - (float) (fwd / RANGE * radius);
            d.fill(px, py, 4.0F, 4.0F, half + 0.8F, 2.0F,
                HoloStyle.alpha(pipColor(e), a));
            if (++drawn >= MAX_PIPS) break;
        }

        // self marker
        d.fill(x(), y(), 5.0F, 5.0F, half + 1.0F, 2.5F,
            HoloStyle.alpha(HoloStyle.ACCENT, a));
    }

    private static int pipColor(Entity e) {
        if (e instanceof Player) return 0xFFFF6B6B;
        if (e instanceof Enemy) return 0xFFFFA33E;
        if (e instanceof Animal) return 0xFF6BE38A;
        if (e instanceof ItemEntity) return 0xFFFFE066;
        return 0xFF9AB4CC;
    }
}
