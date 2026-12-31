package client.misc;

import client.core.ModuleManager;
import client.misc.NameProtect;
import client.misc.CustomChat;
import client.misc.ChatFilter;
import client.misc.AutoReply;
import client.misc.ToolTipsPlus;
import client.misc.ItemPhysics;
import client.misc.NoHurtCam;
import client.misc.NoFireOverlay;
import client.misc.NoPotionOverlay;
import client.misc.Fullbright;
import client.misc.GammaSlider;
import client.misc.FOVChanger;
import client.misc.TimeChanger;
import client.misc.WeatherChanger;
import client.misc.Panic;
import client.misc.ServerInfo;
import client.misc.StreamerMode;
import client.misc.FPSBooster;
import client.misc.ClearWater;
import client.misc.LowShield;

/** Registers the modules belonging to the misc package. */
public final class MiscModuleRegistry {
    private MiscModuleRegistry() {}
    public static void register(ModuleManager manager) {
        manager.register(new NameProtect());
        manager.register(new CustomChat());
        manager.register(new ChatFilter());
        manager.register(new AutoReply());
        manager.register(new ToolTipsPlus());
        manager.register(new ItemPhysics());
        manager.register(new NoHurtCam());
        manager.register(new NoFireOverlay());
        manager.register(new NoPotionOverlay());
        manager.register(new Fullbright());
        manager.register(new GammaSlider());
        manager.register(new FOVChanger());
        manager.register(new TimeChanger());
        manager.register(new WeatherChanger());
        manager.register(new Panic());
        manager.register(new ServerInfo());
        manager.register(new StreamerMode());
        manager.register(new FPSBooster());
        manager.register(new ClearWater());
        manager.register(new LowShield());
    }
}
