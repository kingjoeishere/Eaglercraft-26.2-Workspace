package client.combat;

import client.core.ModuleManager;
import client.combat.SprintResetHelper;
import client.combat.ComboCounter;
import client.combat.ReachDisplay;
import client.combat.CPSCounter;
import client.combat.TargetHUD;
import client.combat.MaceSmashIndicator;
import client.combat.WindChargeCooldown;
import client.combat.SpearRangeIndicator;
import client.combat.HitColor;
import client.combat.CriticalParticles;
import client.combat.ShieldStatus;
import client.combat.TotemCounter;
import client.combat.ArmorHUD;
import client.combat.PotionHUD;
import client.combat.CrosshairPlus;
import client.combat.AutoGG;
import client.combat.DuelStats;
import client.combat.DamageNumbers;
import client.combat.SwingAnimation;
import client.combat.PearlCooldown;

/** Registers the modules belonging to the combat package. */
public final class CombatModuleRegistry {
    private CombatModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new SprintResetHelper());
        manager.register(new ComboCounter());
        manager.register(new ReachDisplay());
        manager.register(new CPSCounter());
        manager.register(new TargetHUD());
        manager.register(new MaceSmashIndicator());
        manager.register(new WindChargeCooldown());
        manager.register(new SpearRangeIndicator());
        manager.register(new HitColor());
        manager.register(new CriticalParticles());
        manager.register(new ShieldStatus());
        manager.register(new TotemCounter());
        manager.register(new ArmorHUD());
        manager.register(new PotionHUD());
        manager.register(new CrosshairPlus());
        manager.register(new AutoGG());
        manager.register(new DuelStats());
        manager.register(new DamageNumbers());
        manager.register(new SwingAnimation());
        manager.register(new PearlCooldown());
    }
}
