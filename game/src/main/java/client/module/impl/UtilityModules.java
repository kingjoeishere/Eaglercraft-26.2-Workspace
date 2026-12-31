package client.module.impl;

import client.module.ClientModule;
import client.module.HudCanvas;
import client.module.Setting;

/** Initial safe client-side module set. Game-state adapters are injected in later integration steps. */
public final class UtilityModules {
    private UtilityModules() {}

    public static final class CoordinatesHUD extends ClientModule {
        private float x, y, z;
        public CoordinatesHUD() {
            super("CoordinatesHUD", "Displays the local player's position.", Category.MOVEMENT, 0);
            addSetting(new Setting.BooleanValue("Show Nether Coordinates", true));
        }
        public void setPosition(float x, float y, float z) { this.x=x; this.y=y; this.z=z; }
        public void onHudRender(HudCanvas canvas, float dt) {
            canvas.roundedRect(8, 8, 150, 28, 6, 0xB8101218);
            canvas.text("XYZ  " + (int)x + "  " + (int)y + "  " + (int)z, 16, 26, 0xFFF3F6FF, 1.0f);
        }
    }

    public static final class CPSCounter extends ClientModule {
        private int cps;
        public CPSCounter() { super("CPSCounter", "Displays clicks per second.", Category.COMBAT_HUD, 0); }
        public void setCps(int cps) { this.cps = Math.max(0, cps); }
        public void onHudRender(HudCanvas canvas, float dt) {
            canvas.roundedRect(8, 42, 82, 25, 6, 0xB8101218);
            canvas.text("CPS  " + cps, 16, 59, 0xFFF3F6FF, 1.0f);
        }
    }

    public static final class Speedometer extends ClientModule {
        private float blocksPerSecond;
        public Speedometer() { super("Speedometer", "Shows horizontal movement speed.", Category.MOVEMENT, 0); }
        public void setBlocksPerSecond(float value) { blocksPerSecond = Math.max(0, value); }
        public void onHudRender(HudCanvas canvas, float dt) {
            canvas.roundedRect(8, 72, 112, 25, 6, 0xB8101218);
            canvas.text("BPS  " + (int)(blocksPerSecond * 100) / 100.0f, 16, 89, 0xFFF3F6FF, 1.0f);
        }
    }

    public static final class Zoom extends ClientModule {
        public final Setting.NumberValue zoomFov = new Setting.NumberValue("Zoom FOV", 25, 5, 70);
        public Zoom() { super("Zoom", "Smooth client-side camera zoom.", Category.PLAYER, 0); addSetting(zoomFov); getAnimationSetting().setValue("OutExpo"); }
    }

    public static final class Fullbright extends ClientModule {
        public Fullbright() { super("Fullbright", "Client-side brightness adjustment.", Category.MISC, 0); addSetting(gamma); }
        public final Setting.NumberValue gamma = new Setting.NumberValue("Gamma", 1.0f, 0.0f, 1.0f);
    }

    public static final class Keystrokes extends ClientModule {
        public Keystrokes() { super("Keystrokes", "Displays movement and mouse input.", Category.CLIENT, 0); }
        // Rendered by HudLayout so the editor's saved coordinates are respected.
    }

    public static final class CrosshairPlus extends ClientModule {
        public CrosshairPlus() { super("CrosshairPlus", "Customizes the local crosshair appearance.", Category.RENDER, 0); addSetting(gap); }
        public final Setting.NumberValue gap = new Setting.NumberValue("Gap", 3, 0, 12);
    }

    public static final class Notifications extends ClientModule {
        public Notifications() { super("Notifications", "Enables animated client status toasts.", Category.CLIENT, 0); }
    }

    public static final class ArrayListHUD extends ClientModule {
        public ArrayListHUD() { super("ArrayList", "Shows enabled client modules with animated rows.", Category.CLIENT, 0); addSetting(colorMode); addSetting(rowAnimation); }
        public final Setting.ModeValue colorMode = new Setting.ModeValue("Color Mode", "Gradient",
                new String[] {"Static", "Gradient", "Chroma Wave", "Gradient Flow", "Glow", "Shimmer"});
        public final Setting.ModeValue rowAnimation = new Setting.ModeValue("Row Animation", "Slide",
                new String[] {"Slide", "Bounce", "Scale"});
    }
}
