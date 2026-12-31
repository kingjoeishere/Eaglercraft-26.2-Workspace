package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** MotionBlur: individually registered movement client module. */
public final class MotionBlur extends ClientModule {
    public MotionBlur() {
        super("MotionBlur", "Motion Blur client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
