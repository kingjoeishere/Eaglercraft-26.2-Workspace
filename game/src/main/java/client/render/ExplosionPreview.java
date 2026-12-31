package client.render;

import client.module.ClientModule;
import client.module.Setting;

/** ExplosionPreview: individually registered render client module. */
public final class ExplosionPreview extends ClientModule {
    public ExplosionPreview() {
        super("ExplosionPreview", "Explosion Preview client utility.", Category.RENDER, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
