package client.movement;

import client.module.ClientModule;
import client.module.Setting;

/** SlimesChunkFinder: individually registered movement client module. */
public final class SlimesChunkFinder extends ClientModule {
    public SlimesChunkFinder() {
        super("SlimesChunkFinder", "Slimes Chunk Finder client utility.", Category.MOVEMENT, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
