package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** HorseStats: individually registered movement client module. */
public final class HorseStats extends ClientModule {
    public HorseStats() {
        super("HorseStats", "Horse Stats client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
