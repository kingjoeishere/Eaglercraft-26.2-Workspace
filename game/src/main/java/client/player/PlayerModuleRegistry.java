package client.player;

import client.core.ModuleManager;
import client.player.AutoRespawn;
import client.player.AutoTool;
import client.player.ChestHighlighter;
import client.player.InventoryHUD;
import client.player.ItemCounter;
import client.player.NoRotate;
import client.player.AntiCactus;
import client.player.Freecam;
import client.player.Zoom;
import client.player.NameTags;
import client.player.HealthTags;
import client.player.ExtraParticles;
import client.player.SkinLayersToggle;
import client.player.DeathCoordinates;
import client.player.AutoText;
import client.player.QuickDrop;
import client.player.ToolDurabilityWarn;
import client.player.SaturationHUD;
import client.player.LightLevelOverlay;
import client.player.SoundSubtitlesPlus;

/** Registers the modules belonging to the player package. */
public final class PlayerModuleRegistry {
    private PlayerModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new AutoRespawn());
        manager.register(new AutoTool());
        manager.register(new ChestHighlighter());
        manager.register(new InventoryHUD());
        manager.register(new ItemCounter());
        manager.register(new NoRotate());
        manager.register(new AntiCactus());
        manager.register(new Freecam());
        manager.register(new Zoom());
        manager.register(new NameTags());
        manager.register(new HealthTags());
        manager.register(new ExtraParticles());
        manager.register(new SkinLayersToggle());
        manager.register(new DeathCoordinates());
        manager.register(new AutoText());
        manager.register(new QuickDrop());
        manager.register(new ToolDurabilityWarn());
        manager.register(new SaturationHUD());
        manager.register(new LightLevelOverlay());
        manager.register(new SoundSubtitlesPlus());
    }
}
