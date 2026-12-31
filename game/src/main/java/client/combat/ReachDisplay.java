package client.combat;

import client.module.ClientModule;
import client.module.Setting;

/** ReachDisplay: individually registered combat client module. */
public final class ReachDisplay extends ClientModule {
    public ReachDisplay() {
        super("ReachDisplay", "Reach Display client utility.", Category.COMBAT_HUD, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
