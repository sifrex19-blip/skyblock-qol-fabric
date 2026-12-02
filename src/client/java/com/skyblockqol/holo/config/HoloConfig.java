package com.skyblockqol.holo.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Everything the mod remembers between sessions: visual settings, waypoints,
 * the daily checklist, panel profiles and the last-session summary.
 * Persisted as pretty JSON at {@code config/skyblock-qol.json}.
 */
public final class HoloConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE =
        FabricLoader.getInstance().getConfigDir().resolve("skyblock-qol.json");

    // ------------------------------------------------------------- visuals
    public String theme = "CYAN";
    public float hue = 190.0F;
    public float opacity = 0.9F;
    public float glow = 1.0F;
    public boolean hudEnabled = true;
    public boolean chatRulesEnabled = true;

    // -------------------------------------------------------------- bazaar
    /** Optional Hypixel API key; bazaar lookups stay silent without it. */
    public String hypixelApiKey = "";

    // -------------------------------------------------------------- panels
    /** Ids of panels that were open when the game last quit. */
    public List<String> openPanels = new ArrayList<>();

    // ----------------------------------------------------------- waypoints
    public static final class Waypoint {
        public String name;
        public double x;
        public double y;
        public double z;

        public Waypoint(String name, double x, double y, double z) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    public List<Waypoint> waypoints = new ArrayList<>();

    // ----------------------------------------------------------- checklist
    public static final class ChecklistItem {
        public String id;
        public boolean daily;
        public boolean done;

        public ChecklistItem(String id, boolean daily) {
            this.id = id;
            this.daily = daily;
        }
    }

    public List<ChecklistItem> checklist = new ArrayList<>();
    public String dailyKey = "";
    public String weeklyKey = "";

    // ------------------------------------------------------------ profiles
    public static final class Profile {
        public String name = "DEFAULT";
        public String theme = "CYAN";
        public float hue = 190.0F;
        public float opacity = 0.9F;
        public float glow = 1.0F;
        public boolean hud = true;
        public boolean chat = true;
        public List<String> openPanels = new ArrayList<>();
    }

    public List<Profile> profiles = new ArrayList<>();
    public int activeProfile = 0;

    // ------------------------------------------------------------- session
    public static final class SessionStat {
        public double xp;
        public long ms;
        public long at;
        public int slayer;
        public int fish;
        public int sea;
    }

    /** Summary of the previous world session, shown as a toast on join. */
    public SessionStat lastSession = new SessionStat();

    /** Set when in-memory state changed and must be written to disk. */
    public transient boolean dirty;

    public void touch() {
        dirty = true;
    }

    // ----------------------------------------------------------------- io
    public static HoloConfig load() {
        HoloConfig cfg = new HoloConfig();
        try {
            if (Files.exists(FILE)) {
                HoloConfig parsed = GSON.fromJson(Files.readString(FILE), HoloConfig.class);
                if (parsed != null) cfg = parsed;
            }
        } catch (Exception ignored) {
            // Corrupt config: fall back to defaults rather than crash the game.
        }
        cfg.seed();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
            dirty = false;
        } catch (Exception ignored) {
        }
    }

    /** Fills any field a older/shorter JSON file may be missing. */
    private void seed() {
        if (theme == null) theme = "CYAN";
        if (hypixelApiKey == null) hypixelApiKey = "";
        if (openPanels == null) openPanels = new ArrayList<>();
        if (waypoints == null) waypoints = new ArrayList<>();
        if (checklist == null) checklist = new ArrayList<>();
        if (profiles == null) profiles = new ArrayList<>();
        if (lastSession == null) lastSession = new SessionStat();
        if (dailyKey == null) dailyKey = "";
        if (weeklyKey == null) weeklyKey = "";

        if (checklist.isEmpty()) {
            checklist.add(new ChecklistItem("commissions", true));
            checklist.add(new ChecklistItem("foraging", true));
            checklist.add(new ChecklistItem("mining", true));
            checklist.add(new ChecklistItem("farming", true));
            checklist.add(new ChecklistItem("slayer", true));
            checklist.add(new ChecklistItem("fishing", true));
            checklist.add(new ChecklistItem("museum", false));
            checklist.add(new ChecklistItem("experiments", false));
            dailyKey = LocalDate.now().toString();
            weeklyKey = LocalDate.now().with(DayOfWeek.MONDAY).toString();
        }

        if (profiles.isEmpty()) {
            Profile def = new Profile();
            def.name = "DEFAULT";
            Profile farm = new Profile();
            farm.name = "FARMING";
            farm.theme = "GREEN";
            farm.hue = 140.0F;
            farm.openPanels = List.of("stats", "dash");
            Profile dung = new Profile();
            dung.name = "DUNGEON";
            dung.theme = "AMBER";
            dung.hue = 35.0F;
            dung.openPanels = List.of("roster", "radar", "dash");
            profiles.add(def);
            profiles.add(farm);
            profiles.add(dung);
        }
    }

    // -------------------------------------------------------- checklist tick
    /** Clears due items when the local day / ISO week rolls over. */
    public void tickChecklist() {
        String day = LocalDate.now().toString();
        String week = LocalDate.now().with(DayOfWeek.MONDAY).toString();
        boolean dailyDue = !day.equals(dailyKey);
        boolean weeklyDue = !week.equals(weeklyKey);
        if (!dailyDue && !weeklyDue) return;
        for (ChecklistItem item : checklist) {
            if (dailyDue && item.daily) item.done = false;
            if (weeklyDue && !item.daily) item.done = false;
        }
        dailyKey = day;
        weeklyKey = week;
        dirty = true;
    }
}
