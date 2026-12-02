package com.skyblockqol.holo;

import net.minecraft.resources.Identifier;

/**
 * Shared constants for the holographic panel system: sizes, timing and palette.
 *
 * <p>Panel space is pixel based with the origin at the panel centre, +X to the
 * right, +Y <b>down</b> and +Z coming out of the front face. {@link #SCALE}
 * converts panel pixels to world blocks.</p>
 *
 * <p>The accent half of the palette is hue-derived: {@link #applyHue(float)}
 * recomputes it from the stored base colours so theme presets and the console
 * hue slider recolour the whole interface at runtime.</p>
 */
public final class HoloStyle {
    private HoloStyle() {}

    /** Blocks per panel pixel. */
    public static final float SCALE = 0.016F;
    /** Panel thickness in pixels. */
    public static final float DEPTH = 3.0F;
    /** Body corner radius in pixels. */
    public static final float CORNER = 6.0F;
    /** Fullbright light value (block 15 / sky 15). */
    public static final int FULLBRIGHT = 15728880;

    /** Open/close animation length in milliseconds. */
    public static final long ANIM_MS = 260;
    /** Hover animation length in milliseconds. */
    public static final long HOVER_MS = 130;
    /** Toggle knob slide animation length in milliseconds. */
    public static final long TOGGLE_MS = 170;

    // ----------------------------------------------------------- theme presets
    /** Preset names cycled by the console THEME button. */
    public static final String[] THEME_NAMES = {"CYAN", "MAGENTA", "AMBER", "GREEN"};
    private static final float[] THEME_HUES = {190.0F, 300.0F, 35.0F, 140.0F};

    /** Active theme preset name. */
    public static String theme = "CYAN";
    /** Active hue in degrees (0..360). */
    public static float hue = 190.0F;

    /** Cycles to the next theme preset; returns its name. */
    public static String cycleTheme() {
        int idx = 0;
        for (int i = 0; i < THEME_NAMES.length; i++) {
            if (THEME_NAMES[i].equals(theme)) { idx = (i + 1) % THEME_NAMES.length; break; }
        }
        theme = THEME_NAMES[idx];
        applyHue(THEME_HUES[idx]);
        return theme;
    }

    // ------------------------------------------------- base (source) palette
    private static final int B_FRAME          = 0xFF7DE9FF;
    private static final int B_GLOW           = 0x5535E0FF;
    private static final int B_TITLE_BG       = 0x66173A57;
    private static final int B_TITLE_FG       = 0xFFCFF6FF;
    private static final int B_LABEL          = 0xFFA9C6DA;
    private static final int B_ACCENT         = 0xFF35E0FF;
    private static final int B_BUTTON_BG_HOVER = 0xB035E0FF;
    private static final int B_BUTTON_FG      = 0xFFDFF9FF;
    private static final int B_BUTTON_FG_HOVER = 0xFF04121E;
    private static final int B_BUTTON_SIDE    = 0x991E4A66;
    private static final int B_TRACK_ON       = 0x991E7A55;
    private static final int B_KNOB_ON        = 0xFF7DFFC8;
    private static final int B_FILL           = 0xFF35E0FF;
    private static final int B_FILL_DIM       = 0xFF1E6C7E;
    private static final int B_BAR_EDGE       = 0x997DE9FF;
    private static final int B_SWEEP          = 0x667DE9FF;

    // -------------------------------------------------------- live palette
    public static int GLASS          = 0x5A0A1626;
    public static int GLASS_BACK     = 0x46060D18;
    public static int SIDE           = 0x9913293F;
    public static int FRAME          = B_FRAME;
    public static int GLOW           = B_GLOW;
    public static int TITLE_BG       = B_TITLE_BG;
    public static int TITLE_FG       = B_TITLE_FG;
    public static int LABEL          = B_LABEL;
    public static int ACCENT         = B_ACCENT;
    public static int BUTTON_BG      = 0x7A0E2438;
    public static int BUTTON_BG_HOVER = B_BUTTON_BG_HOVER;
    public static int BUTTON_FG      = B_BUTTON_FG;
    public static int BUTTON_FG_HOVER = B_BUTTON_FG_HOVER;
    public static int BUTTON_SIDE    = B_BUTTON_SIDE;
    public static int TRACK_OFF      = 0x880A1428;
    public static int TRACK_ON       = B_TRACK_ON;
    public static int KNOB_OFF       = 0xFF8FA6B8;
    public static int KNOB_ON        = B_KNOB_ON;
    public static int GROOVE         = 0x99050B14;
    public static int FILL           = B_FILL;
    public static int FILL_DIM       = B_FILL_DIM;
    public static int BAR_EDGE       = B_BAR_EDGE;
    public static int STRIPE         = 0x2E000000;
    public static int SWEEP          = B_SWEEP;

    /** Recomputes the accent palette for the given hue in degrees. */
    public static void applyHue(float h) {
        hue = ((h % 360.0F) + 360.0F) % 360.0F;
        FRAME           = shift(B_FRAME, hue);
        GLOW            = shift(B_GLOW, hue);
        TITLE_BG        = shift(B_TITLE_BG, hue);
        TITLE_FG        = shift(B_TITLE_FG, hue);
        LABEL           = shift(B_LABEL, hue);
        ACCENT          = shift(B_ACCENT, hue);
        BUTTON_BG_HOVER = shift(B_BUTTON_BG_HOVER, hue);
        BUTTON_FG       = shift(B_BUTTON_FG, hue);
        BUTTON_FG_HOVER = shift(B_BUTTON_FG_HOVER, hue);
        BUTTON_SIDE     = shift(B_BUTTON_SIDE, hue);
        TRACK_ON        = shift(B_TRACK_ON, hue);
        KNOB_ON         = shift(B_KNOB_ON, hue);
        FILL            = shift(B_FILL, hue);
        FILL_DIM        = shift(B_FILL_DIM, hue);
        BAR_EDGE        = shift(B_BAR_EDGE, hue);
        SWEEP           = shift(B_SWEEP, hue);
    }

    /** Replaces the hue of an ARGB colour, keeping alpha/saturation/lightness. */
    static int shift(int argb, float targetHue) {
        int r = chan(argb, 16), g = chan(argb, 8), b = chan(argb, 0);
        float rf = r / 255.0F, gf = g / 255.0F, bf = b / 255.0F;
        float max = Math.max(rf, Math.max(gf, bf));
        float min = Math.min(rf, Math.min(gf, bf));
        float l = (max + min) / 2.0F;
        float s = 0.0F;
        if (max != min) {
            float d = max - min;
            s = l > 0.5F ? d / (2.0F - max - min) : d / (max + min);
        }
        return (chan(argb, 24) << 24) | hslToRgb(targetHue, s, l);
    }

    private static int hslToRgb(float h, float s, float l) {
        if (s == 0.0F) {
            int v = (int) (l * 255.0F);
            return (v << 16) | (v << 8) | v;
        }
        float q = l < 0.5F ? l * (1.0F + s) : l + s - l * s;
        float p = 2.0F * l - q;
        float hk = ((h % 360.0F) + 360.0F) % 360.0F / 360.0F;
        int r = (int) (hue2rgb(p, q, hk + 1.0F / 3.0F) * 255.0F);
        int g = (int) (hue2rgb(p, q, hk) * 255.0F);
        int b = (int) (hue2rgb(p, q, hk - 1.0F / 3.0F) * 255.0F);
        return (r << 16) | (g << 8) | b;
    }

    private static float hue2rgb(float p, float q, float t) {
        if (t < 0.0F) t += 1.0F;
        if (t > 1.0F) t -= 1.0F;
        if (t < 1.0F / 6.0F) return p + (q - p) * 6.0F * t;
        if (t < 1.0F / 2.0F) return q;
        if (t < 2.0F / 3.0F) return p + (q - p) * (2.0F / 3.0F - t) * 6.0F;
        return p;
    }

    /** Solid white texture; all colour comes from vertex colours. */
    public static final Identifier TEXTURE =
        Identifier.fromNamespaceAndPath("skyblock-qol", "textures/gui/holo.png");

    /** Scales the alpha channel of an ARGB colour. */
    public static int alpha(int argb, float factor) {
        float f = Math.min(1.0F, Math.max(0.0F, factor));
        int a = (int) (((argb >>> 24) & 0xFF) * f);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    /** Linear blend between two ARGB colours. */
    public static int mix(int from, int to, float t) {
        float k = Math.min(1.0F, Math.max(0.0F, t));
        int a = chan(from, 24) + (int) ((chan(to, 24) - chan(from, 24)) * k);
        int r = chan(from, 16) + (int) ((chan(to, 16) - chan(from, 16)) * k);
        int g = chan(from, 8) + (int) ((chan(to, 8) - chan(from, 8)) * k);
        int b = chan(from, 0) + (int) ((chan(to, 0) - chan(from, 0)) * k);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int chan(int argb, int shift) {
        return (argb >>> shift) & 0xFF;
    }
}
