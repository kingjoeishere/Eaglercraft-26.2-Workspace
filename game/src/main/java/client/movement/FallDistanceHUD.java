package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** FallDistanceHUD: individually registered movement client module. */
public final class FallDistanceHUD extends ClientModule {
    public FallDistanceHUD() {
        super("FallDistanceHUD", "Fall Distance HUD client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
