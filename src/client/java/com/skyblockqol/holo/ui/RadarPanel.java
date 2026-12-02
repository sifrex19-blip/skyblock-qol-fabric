package com.skyblockqol.holo.ui;

import com.skyblockqol.SkyblockQolClient;
import com.skyblockqol.holo.HoloLang;

/** Mini radar panel hosting the {@link HoloRadar} widget. */
public final class RadarPanel extends HoloPanel {
    public RadarPanel() {
        super(HoloLang.t("panel.radar"), 150, 150);
        setFollowPlayer(false);
        setFollowDistance(2.8F);
        setFooter(HoloLang.t("radar.footnote"));

        add(new HoloButton(63, -66, 16, 12, "X",
            () -> SkyblockQolClient.HOLO.togglePanel("radar")));
        add(new HoloRadar(0, 4, 110, 110));
    }
}
