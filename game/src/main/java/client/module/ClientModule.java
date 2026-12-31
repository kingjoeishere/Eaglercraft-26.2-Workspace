package client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Base class for client-side utility, HUD and cosmetic modules. */
public abstract class ClientModule {
    public enum Category { COMBAT_HUD, MOVEMENT, PLAYER, MISC, CLIENT, RENDER }
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<Setting<?>>();
    private final Setting.ModeValue animation =
            new Setting.ModeValue("Animation", "Slide",
                    new String[] {"None", "Linear", "CubicBezier", "Fade", "Slide", "Bounce", "BackOut", "Scale", "OutExpo", "Spring"});
    private int keybind;
    private boolean enabled;

    protected ClientModule(String name, String description, Category category, int keybind) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.keybind = keybind;
        settings.add(animation);
    }

    public final String getName() { return name; }
    public final String getDescription() { return description; }
    public final Category getCategory() { return category; }
    public final int getKeybind() { return keybind; }
    public final void setKeybind(int keybind) { this.keybind = Math.max(0, keybind); }
    public final boolean isEnabled() { return enabled; }
    public final Setting.ModeValue getAnimationSetting() { return animation; }
    public final List<Setting<?>> getSettings() { return Collections.unmodifiableList(settings); }

    protected final void addSetting(Setting<?> setting) {
        if (setting != null) settings.add(setting);
    }

    public final void setEnabled(boolean next) {
        if (enabled == next) return;
        enabled = next;
        if (enabled) onEnable(); else onDisable();
    }

    public final void toggle() { setEnabled(!enabled); }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick(float deltaTime) {}
    public void onHudRender(HudCanvas canvas, float deltaTime) {}
}
