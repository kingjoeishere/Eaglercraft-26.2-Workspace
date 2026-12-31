package client.client;

import client.module.ClientModule;
import client.module.Setting;

/** ToggleMessages: individually registered client client module. */
public final class ToggleMessages extends ClientModule {
    public ToggleMessages() {
        super("ToggleMessages", "Toggle Messages client utility.", Category.CLIENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
