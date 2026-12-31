package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** Speedometer: individually registered movement client module. */
public final class Speedometer extends ClientModule {
    public Speedometer() {
        super("Speedometer", "Speedometer client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
