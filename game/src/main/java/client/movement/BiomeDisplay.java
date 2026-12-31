package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** BiomeDisplay: individually registered movement client module. */
public final class BiomeDisplay extends ClientModule {
    public BiomeDisplay() {
        super("BiomeDisplay", "Biome Display client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
