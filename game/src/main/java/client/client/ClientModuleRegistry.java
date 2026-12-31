package client.client;

import client.core.ModuleManager;
import client.client.ClickGUI;
import client.client.HUDEditor;
import client.client.ArrayList;
import client.client.Watermark;
import client.client.CustomFont;
import client.client.ToggleMessages;
import client.client.Notifications;
import client.client.TabGUI;
import client.client.KeybindManager;
import client.client.ConfigSystem;
import client.client.ProfileSwitcher;
import client.client.ClientChat;
import client.client.MusicPlayer;
import client.client.ScreenshotPlus;
import client.client.Waypoints;
import client.client.ThemeManager;
import client.client.Keystrokes;
import client.client.ClockHUD;
import client.client.MemoryHUD;
import client.client.SessionTimer;

/** Registers the modules belonging to the client package. */
public final class ClientModuleRegistry {
    private ClientModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new ClickGUI());
        manager.register(new HUDEditor());
        manager.register(new ArrayList());
        manager.register(new Watermark());
        manager.register(new CustomFont());
        manager.register(new ToggleMessages());
        manager.register(new Notifications());
        manager.register(new TabGUI());
        manager.register(new KeybindManager());
        manager.register(new ConfigSystem());
        manager.register(new ProfileSwitcher());
        manager.register(new ClientChat());
        manager.register(new MusicPlayer());
        manager.register(new ScreenshotPlus());
        manager.register(new Waypoints());
        manager.register(new ThemeManager());
        manager.register(new Keystrokes());
        manager.register(new ClockHUD());
        manager.register(new MemoryHUD());
        manager.register(new SessionTimer());
    }
}
