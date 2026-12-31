package client.player;

import client.module.ClientModule;
import client.module.Setting;

/** SkinLayersToggle: individually registered player client module. */
public final class SkinLayersToggle extends ClientModule {
    public SkinLayersToggle() {
        super("SkinLayersToggle", "Skin Layers Toggle client utility.", Category.PLAYER, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
