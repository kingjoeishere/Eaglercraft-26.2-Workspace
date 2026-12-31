package client.misc;

import client.module.ClientModule;
import client.module.Setting;

/** ToolTipsPlus: individually registered misc client module. */
public final class ToolTipsPlus extends ClientModule {
    public ToolTipsPlus() {
        super("ToolTipsPlus", "Tool Tips Plus client utility.", Category.MISC, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
