package com.skyblockqol.holo.toast;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Queue of holographic toast cards (chat-rule hits, level-up milestones,
 * session summaries). Toasts are camera-anchored world geometry rendered by
 * {@link com.skyblockqol.holo.render.HoloRenderer} - never a 2D overlay.
 */
public final class ToastManager {
    public record Toast(String title, String body, long bornAt, long ttl) {}

    private static final int MAX = 4;
    private static final long DEDUPE_MS = 2500;

    private final List<Toast> toasts = new ArrayList<>();

    public void push(String title, String body) {
        push(title, body, 4200);
    }

    public void push(String title, String body, long ttl) {
        long now = System.currentTimeMillis();
        // Refresh instead of stacking when the same event repeats quickly.
        for (int i = toasts.size() - 1; i >= 0; i--) {
            Toast t = toasts.get(i);
            if (t.title().equals(title) && t.body().equals(body)
                && now - t.bornAt() < DEDUPE_MS) {
                toasts.remove(i);
                toasts.add(new Toast(title, body, now, ttl));
                trim();
                return;
            }
        }
        toasts.add(new Toast(title, body, now, ttl));
        trim();
    }

    private void trim() {
        while (toasts.size() > MAX) toasts.remove(0);
    }

    public void tick(long now) {
        Iterator<Toast> it = toasts.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            if (now - t.bornAt() > t.ttl()) it.remove();
        }
    }

    public List<Toast> list() {
        return toasts;
    }
}
