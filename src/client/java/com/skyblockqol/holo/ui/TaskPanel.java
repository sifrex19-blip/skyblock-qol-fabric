package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;
import com.skyblockqol.holo.HoloStyle;
import com.skyblockqol.holo.config.HoloConfig;
import java.util.List;

/**
 * Daily/weekly checklist. Each row is a toggle bound to a persisted
 * {@link HoloConfig.ChecklistItem}; the config resets due items automatically
 * when the local day or ISO week rolls over.
 */
public final class TaskPanel extends HoloPanel {
    private static final int MAX_ROWS = 9;

    public TaskPanel() {
        super(HoloLang.t("panel.tasks"), 150, 150);
        setFollowPlayer(false);
        setFollowDistance(2.8F);

        add(new HoloButton(63, -66, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("tasks")));

        List<HoloConfig.ChecklistItem> items = SkyblockQolClient.CONFIG.checklist;
        int rows = Math.min(items.size(), MAX_ROWS);
        for (int i = 0; i < rows; i++) {
            HoloConfig.ChecklistItem item = items.get(i);
            float y = -48.0F + i * 14.0F;
            add(new HoloToggle(0, y, 116, 13, HoloLang.t("task." + item.id),
                () -> item.done,
                done -> {
                    item.done = done;
                    SkyblockQolClient.CONFIG.touch();
                }));
        }

        add(new HoloLabel(0, 65, 130, 10, this::summary, () -> HoloStyle.ACCENT));
    }

    private String summary() {
        List<HoloConfig.ChecklistItem> items = SkyblockQolClient.CONFIG.checklist;
        int done = 0;
        for (HoloConfig.ChecklistItem item : items) {
            if (item.done) done++;
        }
        return HoloLang.t("task.done", done, items.size());
    }
}
