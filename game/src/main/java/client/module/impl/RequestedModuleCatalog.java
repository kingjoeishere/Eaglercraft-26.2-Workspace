package client.module.impl;

import client.core.ModuleManager;
import client.module.ClientModule;
import client.module.Setting;

/**
 * Requested module catalog. These entries provide real enable state, keybinds and
 * validated settings. Game-specific behavior is attached through Eaglercraft
 * lifecycle/render adapters; modules that need those adapters remain inert until
 * that integration is added.
 */
public final class RequestedModuleCatalog {
    private RequestedModuleCatalog() {}

    private static final String[] COMBAT = {
        "SprintResetHelper", "ComboCounter", "ReachDisplay", "CPSCounter", "TargetHUD",
        "MaceSmashIndicator", "WindChargeCooldown", "SpearRangeIndicator", "HitColor",
        "CriticalParticles", "ShieldStatus", "TotemCounter", "ArmorHUD", "PotionHUD",
        "CrosshairPlus", "AutoGG", "DuelStats", "DamageNumbers", "SwingAnimation", "PearlCooldown"
    };
    private static final String[] MOVEMENT = {
        "ToggleSprint", "ToggleSneak", "ParkourHelper", "SafeWalk", "AutoWalk",
        "ElytraTelemetry", "Speedometer", "JumpCircle", "MotionBlur", "StepAssist",
        "Breadcrumbs", "WaypointNavigator", "CoordinatesHUD", "ChunkBorders", "BiomeDisplay",
        "SlimesChunkFinder", "VelocityIndicator", "FallDistanceHUD", "HorseStats", "BoatTelemetry"
    };
    private static final String[] PLAYER = {
        "AutoRespawn", "AutoTool", "ChestHighlighter", "InventoryHUD", "ItemCounter",
        "NoRotate", "AntiCactus", "Freecam", "Zoom", "NameTags",
        "HealthTags", "ExtraParticles", "SkinLayersToggle", "DeathCoordinates", "AutoText",
        "QuickDrop", "ToolDurabilityWarn", "SaturationHUD", "LightLevelOverlay", "SoundSubtitlesPlus"
    };
    private static final String[] MISC = {
        "NameProtect", "CustomChat", "ChatFilter", "AutoReply", "ToolTipsPlus",
        "ItemPhysics", "NoHurtCam", "NoFireOverlay", "NoPotionOverlay", "Fullbright",
        "GammaSlider", "FOVChanger", "TimeChanger", "WeatherChanger", "Panic",
        "ServerInfo", "StreamerMode", "FPSBooster", "ClearWater", "LowShield"
    };
    private static final String[] CLIENT = {
        "ClickGUI", "HUDEditor", "ArrayList", "Watermark", "CustomFont",
        "ToggleMessages", "Notifications", "TabGUI", "KeybindManager", "ConfigSystem",
        "ProfileSwitcher", "ClientChat", "MusicPlayer", "ScreenshotPlus", "Waypoints",
        "ThemeManager", "Keystrokes", "ClockHUD", "MemoryHUD", "SessionTimer"
    };
    private static final String[] RENDER = {
        "PlayerESP", "ItemESP", "StorageESP", "Tracers", "Chams",
        "Trajectories", "BlockOverlay", "HoleESP", "LightOverlay", "TargetRing",
        "ChinaHat", "WingsCosmetic", "CapeSystem", "CustomSky", "FogChanger",
        "Hitboxes", "EntityHealthBars", "ExplosionPreview", "BeaconRange", "StructureBounds"
    };

    public static void registerInto(ModuleManager manager) {
        register(manager, COMBAT, ClientModule.Category.COMBAT_HUD);
        register(manager, MOVEMENT, ClientModule.Category.MOVEMENT);
        register(manager, PLAYER, ClientModule.Category.PLAYER);
        register(manager, MISC, ClientModule.Category.MISC);
        register(manager, CLIENT, ClientModule.Category.CLIENT);
        register(manager, RENDER, ClientModule.Category.RENDER);
    }

    private static void register(ModuleManager manager, String[] names, ClientModule.Category category) {
        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            if (manager.get(name) == null) manager.register(new CatalogModule(name, category));
        }
    }

    private static final class CatalogModule extends ClientModule {
        CatalogModule(String name, Category category) {
            super(name, description(name, category), category, 0);
            addSetting(new Setting.BooleanValue("Show Indicator", true));
            addSetting(new Setting.NumberValue("Opacity", 0.85f, 0.10f, 1.0f));
            addSetting(new Setting.NumberValue("Scale", 1.0f, 0.50f, 1.50f));
            addSetting(new Setting.ModeValue("Style", "Default",
                    new String[] {"Default", "Compact", "Minimal"}));
            addSpecializedSettings(name);
        }

        private void addSpecializedSettings(String name) {
            if ("Zoom".equals(name)) {
                addSetting(new Setting.NumberValue("Zoom FOV", 25.0f, 5.0f, 70.0f));
                getAnimationSetting().setValue("OutExpo");
            } else if ("ArrayList".equals(name)) {
                addSetting(new Setting.ModeValue("Row Animation", "Slide",
                        new String[] {"Slide", "Bounce", "Scale"}));
            } else if ("JumpCircle".equals(name)) {
                addSetting(new Setting.ModeValue("Effect", "Ripple",
                        new String[] {"Ripple", "Wave", "Star"}));
            } else if ("SwingAnimation".equals(name)) {
                addSetting(new Setting.ModeValue("Swing Style", "Smooth",
                        new String[] {"Smooth", "Spin", "Exhibition"}));
            } else if ("TimeChanger".equals(name)) {
                addSetting(new Setting.ModeValue("Time", "Day",
                        new String[] {"Day", "Sunset", "Night", "Custom"}));
            } else if ("WeatherChanger".equals(name)) {
                addSetting(new Setting.ModeValue("Weather", "Clear",
                        new String[] {"Clear", "Rain", "Thunder"}));
            } else if ("GammaSlider".equals(name) || "Fullbright".equals(name)) {
                addSetting(new Setting.NumberValue("Gamma", 1.0f, 0.0f, 1.0f));
            } else if ("FOVChanger".equals(name)) {
                addSetting(new Setting.NumberValue("FOV", 70.0f, 30.0f, 110.0f));
            } else if ("MotionBlur".equals(name)) {
                addSetting(new Setting.NumberValue("Blur Strength", 0.25f, 0.0f, 0.8f));
            } else if ("CrosshairPlus".equals(name)) {
                addSetting(new Setting.NumberValue("Gap", 3.0f, 0.0f, 12.0f));
            } else if ("TargetHUD".equals(name) || "InventoryHUD".equals(name)
                    || "ArmorHUD".equals(name) || "PotionHUD".equals(name)) {
                addSetting(new Setting.ModeValue("Layout", "Compact",
                        new String[] {"Compact", "Expanded", "Icon Only"}));
            } else if ("Tracers".equals(name) || "PlayerESP".equals(name)
                    || "ItemESP".equals(name) || "StorageESP".equals(name)) {
                addSetting(new Setting.ModeValue("Display", "Outline",
                        new String[] {"Outline", "Box", "Label"}));
            }
        }

        private static String description(String name, Category category) {
            String label = name.replaceAll("([a-z])([A-Z])", "$1 $2").toLowerCase();
            switch (category) {
                case COMBAT_HUD: return "Client-side combat information and visual feedback: " + label + ".";
                case MOVEMENT: return "Movement, navigation, or travel utility: " + label + ".";
                case PLAYER: return "Local player and inventory utility: " + label + ".";
                case MISC: return "Client-side quality-of-life and atmosphere option: " + label + ".";
                case CLIENT: return "Client interface, HUD, or profile utility: " + label + ".";
                default: return "Client-side visual or cosmetic effect: " + label + ".";
            }
        }
    }
}
