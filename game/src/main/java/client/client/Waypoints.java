package client.client;

import client.module.ClientModule;
import client.module.Setting;

/** Waypoints: individually registered client client module. */
public final class Waypoints extends ClientModule {
    public Waypoints() {
        super("Waypoints", "Waypoints client utility.", Category.CLIENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
