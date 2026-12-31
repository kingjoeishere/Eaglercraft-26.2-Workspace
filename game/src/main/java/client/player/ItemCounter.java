package client.player;

import client.module.ClientModule;
import client.module.Setting;

/** ItemCounter: individually registered player client module. */
public final class ItemCounter extends ClientModule {
    public ItemCounter() {
        super("ItemCounter", "Item Counter client utility.", Category.PLAYER, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
