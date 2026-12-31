package client.render;

import client.module.ClientModule;
import client.module.Setting;

/** StructureBounds: individually registered render client module. */
public final class StructureBounds extends ClientModule {
    public StructureBounds() {
        super("StructureBounds", "Structure Bounds client utility.", Category.RENDER, 0);
        addSetting(new Setting.BooleanValue("Enabled Indicator", true));
        addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
        addSetting(new Setting.ModeValue("Style", "Default", new String[] {"Default", "Compact", "Minimal"}));
    }
}
