package client.render;

import client.core.ModuleManager;
import client.render.PlayerESP;
import client.render.ItemESP;
import client.render.StorageESP;
import client.render.Tracers;
import client.render.Chams;
import client.render.Trajectories;
import client.render.BlockOverlay;
import client.render.HoleESP;
import client.render.LightOverlay;
import client.render.TargetRing;
import client.render.ChinaHat;
import client.render.WingsCosmetic;
import client.render.CapeSystem;
import client.render.CustomSky;
import client.render.FogChanger;
import client.render.Hitboxes;
import client.render.EntityHealthBars;
import client.render.ExplosionPreview;
import client.render.BeaconRange;
import client.render.StructureBounds;

/** Registers the modules belonging to the render package. */
public final class RenderModuleRegistry {
    private RenderModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new PlayerESP());
        manager.register(new ItemESP());
        manager.register(new StorageESP());
        manager.register(new Tracers());
        manager.register(new Chams());
        manager.register(new Trajectories());
        manager.register(new BlockOverlay());
        manager.register(new HoleESP());
        manager.register(new LightOverlay());
        manager.register(new TargetRing());
        manager.register(new ChinaHat());
        manager.register(new WingsCosmetic());
        manager.register(new CapeSystem());
        manager.register(new CustomSky());
        manager.register(new FogChanger());
        manager.register(new Hitboxes());
        manager.register(new EntityHealthBars());
        manager.register(new ExplosionPreview());
        manager.register(new BeaconRange());
        manager.register(new StructureBounds());
    }
}
