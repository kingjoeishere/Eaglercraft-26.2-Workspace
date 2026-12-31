package client.client;

import client.module.ClientModule;
import client.module.Setting;

/** SessionTimer: individually registered client client module. */
public final class SessionTimer extends ClientModule {
    public SessionTimer() {
        super("SessionTimer", "Session Timer client utility.", Category.CLIENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
