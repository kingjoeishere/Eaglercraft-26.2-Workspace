package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** ParkourHelper: individually registered movement client module. */
public final class ParkourHelper extends ClientModule {
    public ParkourHelper() {
        super("ParkourHelper", "Parkour Helper client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
