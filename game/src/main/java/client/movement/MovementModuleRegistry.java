package client.movement;

import client.core.ModuleManager;
import client.movement.ToggleSprint;
import client.movement.ToggleSneak;
import client.movement.ParkourHelper;
import client.movement.SafeWalk;
import client.movement.AutoWalk;
import client.movement.ElytraTelemetry;
import client.movement.Speedometer;
import client.movement.JumpCircle;
import client.movement.MotionBlur;
import client.movement.StepAssist;
import client.movement.Breadcrumbs;
import client.movement.WaypointNavigator;
import client.movement.CoordinatesHUD;
import client.movement.ChunkBorders;
import client.movement.BiomeDisplay;
import client.movement.SlimesChunkFinder;
import client.movement.VelocityIndicator;
import client.movement.FallDistanceHUD;
import client.movement.HorseStats;
import client.movement.BoatTelemetry;

/** Registers the modules belonging to the movement package. */
public final class MovementModuleRegistry {
    private MovementModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new ToggleSprint());
        manager.register(new BridgeAssistantModule());
        manager.register(new ToggleSneak());
        manager.register(new ParkourHelper());
        manager.register(new SafeWalk());
        manager.register(new AutoWalk());
        manager.register(new ElytraTelemetry());
        manager.register(new Speedometer());
        manager.register(new JumpCircle());
        manager.register(new MotionBlur());
        manager.register(new StepAssist());
        manager.register(new Breadcrumbs());
        manager.register(new WaypointNavigator());
        manager.register(new CoordinatesHUD());
        manager.register(new ChunkBorders());
        manager.register(new BiomeDisplay());
        manager.register(new SlimesChunkFinder());
        manager.register(new VelocityIndicator());
        manager.register(new FallDistanceHUD());
        manager.register(new HorseStats());
        manager.register(new BoatTelemetry());
    }
}
