package client.core;

import client.module.ClientModule;
import client.module.HudCanvas;
import client.combat.CombatModuleRegistry;
import client.movement.MovementModuleRegistry;
import client.player.PlayerModuleRegistry;
import client.misc.MiscModuleRegistry;
import client.client.ClientModuleRegistry;
import client.render.RenderModuleRegistry;
import client.ui.hud.HudLayout;

/** Explicit category-based bootstrap. Call once from client initialization. */
public final class ClientBootstrap {
    private final ModuleManager modules = new ModuleManager();
    private final HudLayout hudLayout = new HudLayout();
    private final ClientConfigManager config;
    public ClientBootstrap() {
        CombatModuleRegistry.register(modules);
        MovementModuleRegistry.register(modules);
        PlayerModuleRegistry.register(modules);
        MiscModuleRegistry.register(modules);
        ClientModuleRegistry.register(modules);
        RenderModuleRegistry.register(modules);
        hudLayout.add(new HudLayout.Element("ArrayList", 1040, 38, 190, 42));
        hudLayout.add(new HudLayout.Element("Watermark", 12, 12, 150, 34));
        hudLayout.add(new HudLayout.Element("Notifications", 1000, 190, 230, 52));
        hudLayout.add(new HudLayout.Element("TargetHUD", 850, 300, 180, 72));
        hudLayout.add(new HudLayout.Element("Keystrokes", 12, 590, 116, 72));
        config = new ClientConfigManager(modules, hudLayout, new EaglerConfigStorage(), EaglerConfigStorage.defaultConfigPath());
        config.load();
    }
    public ModuleManager getModules() { return modules; }
    public HudLayout getHudLayout() { return hudLayout; }
    public ClientConfigManager getConfig() { return config; }
    public void renderHud(HudCanvas canvas, float deltaTime) { modules.renderHud(canvas, deltaTime); hudLayout.render(canvas, modules); }
    public void onWorldUnload() { for (ClientModule module : modules.getModules()) module.setEnabled(false); }
}
