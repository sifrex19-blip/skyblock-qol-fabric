package com.skyblockqol.holo.price;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skyblockqol.SkyblockQolClient;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * Background bazaar price lookups over the Hypixel public API.
 * The API key is optional: without one the service reports {@link Status#NO_KEY}
 * and every lookup misses, so the panel and tooltips simply show nothing.
 * Runs entirely client side on a JDK http client - no game packets.
 */
public final class PriceService {
    public enum Status { IDLE, NO_KEY, FETCHING, OK, ERROR }

    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(5)).build();
    private static final long STALE_MS = 60_000;
    private static final DateTimeFormatter CLOCK =
        DateTimeFormatter.ofPattern("HH:mm");

    private static volatile Map<String, double[]> prices = Map.of();
    private static volatile Status status = Status.IDLE;
    private static volatile String detail = "";
    private static volatile long fetchedAt;
    private static volatile long lastAttempt;
    private static volatile boolean running;

    private PriceService() {}

    /** Bazaar id for a stack, e.g. minecraft:enchanted_diamond -> ENCHANTED_DIAMOND. */
    public static String idOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        return BuiltInRegistries.ITEM.getKey(stack.getItem())
            .getPath().toUpperCase(Locale.ROOT);
    }

    /** {@code {buyPrice, sellPrice}} for a bazaar id, or null when unknown. */
    public static double[] lookup(String id) {
        if (id == null || id.isEmpty()) return null;
        return prices.get(id);
    }

    /** Starts a fetch at most once a minute unless forced (REFRESH button). */
    public static void refresh(boolean force) {
        String key = SkyblockQolClient.CONFIG.hypixelApiKey == null ? ""
            : SkyblockQolClient.CONFIG.hypixelApiKey.trim();
        if (key.isEmpty()) {
            status = Status.NO_KEY;
            return;
        }
        long now = System.currentTimeMillis();
        if (running) return;
        if (!force && now - lastAttempt < (status == Status.OK ? STALE_MS : 5_000)) return;
        running = true;
        lastAttempt = now;
        status = Status.FETCHING;
        String url = "https://api.hypixel.net/v2/skyblock/bazaar?key=" + key;
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
            .timeout(Duration.ofSeconds(10)).GET().build();
        HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
            .whenComplete((resp, err) -> {
                try {
                    if (err != null) {
                        detail = err.getClass().getSimpleName();
                        status = Status.ERROR;
                    } else if (resp.statusCode() != 200) {
                        detail = "HTTP " + resp.statusCode();
                        status = Status.ERROR;
                    } else {
                        parse(resp.body());
                        detail = "";
                        status = Status.OK;
                    }
                } finally {
                    running = false;
                }
            });
    }

    private static void parse(String body) {
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        JsonObject products = root.getAsJsonObject("products");
        Map<String, double[]> out = new HashMap<>();
        if (products != null) {
            for (String id : products.keySet()) {
                JsonObject p = products.getAsJsonObject(id);
                if (p == null || !p.has("quick_status")) continue;
                JsonObject qs = p.getAsJsonObject("quick_status");
                if (!qs.has("buyPrice") || !qs.has("sellPrice")) continue;
                out.put(id, new double[] {
                    qs.get("buyPrice").getAsDouble(),
                    qs.get("sellPrice").getAsDouble()
                });
            }
        }
        prices = out;
        fetchedAt = System.currentTimeMillis();
    }

    public static Status status() { return status; }
    public static String detail() { return detail; }
    public static boolean isStale() {
        return System.currentTimeMillis() - fetchedAt > STALE_MS;
    }

    /** "12:03" of the last successful fetch, or "" when none yet. */
    public static String updatedLabel() {
        long at = fetchedAt;
        if (at <= 0) return "";
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(at), ZoneId.systemDefault())
            .format(CLOCK);
    }
}
