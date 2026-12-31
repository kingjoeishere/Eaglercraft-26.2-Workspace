package client.misc;

import client.module.ClientModule;
import client.module.Setting;

/** ServerInfo: individually registered misc client module. */
public final class ServerInfo extends ClientModule {
    public ServerInfo() {
        super("ServerInfo", "Server Info client utility.", Category.MISC, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
