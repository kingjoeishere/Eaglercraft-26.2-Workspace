package client.core;

import client.module.ClientModule;
import client.module.Setting;
import client.ui.hud.HudLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Reads/writes module state, keybinds, settings and HUD geometry as one JSON document. */
public final class ClientConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final ModuleManager modules;
    private final HudLayout layout;
    private final ConfigStorage storage;
    private final String path;

    public ClientConfigManager(ModuleManager modules, HudLayout layout, ConfigStorage storage, String path) {
        this.modules = modules;
        this.layout = layout;
        this.storage = storage;
        this.path = path;
    }

    public void load() {
        String raw = storage.readText(path);
        if (raw == null || raw.isEmpty()) return;
        try {
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();
            JsonObject moduleData = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (ClientModule module : modules.getModules()) {
                if (!moduleData.has(module.getName())) continue;
                JsonObject saved = moduleData.getAsJsonObject(module.getName());
                if (saved.has("enabled")) module.setEnabled(saved.get("enabled").getAsBoolean());
                if (saved.has("keybind")) module.setKeybind(saved.get("keybind").getAsInt());
                if (saved.has("settings")) {
                    JsonObject settings = saved.getAsJsonObject("settings");
                    for (Setting<?> setting : module.getSettings()) {
                        if (settings.has(setting.getName())) applySetting(setting, settings.get(setting.getName()));
                    }
                }
            }
            if (root.has("hud")) {
                JsonObject hud = root.getAsJsonObject("hud");
                for (HudLayout.Element element : layout.getElements()) {
                    if (!hud.has(element.id)) continue;
                    JsonObject pos = hud.getAsJsonObject(element.id);
                    if (pos.has("x")) element.x = pos.get("x").getAsFloat();
                    if (pos.has("y")) element.y = pos.get("y").getAsFloat();
                    if (pos.has("width")) element.width = pos.get("width").getAsFloat();
                    if (pos.has("height")) element.height = pos.get("height").getAsFloat();
                }
            }
        } catch (RuntimeException ignored) {
            // A damaged config must never prevent the game from starting.
        }
    }

    public void save() {
        JsonObject root = new JsonObject();
        JsonObject moduleData = new JsonObject();
        for (ClientModule module : modules.getModules()) {
            JsonObject saved = new JsonObject();
            saved.addProperty("enabled", module.isEnabled());
            saved.addProperty("keybind", module.getKeybind());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                Object value = setting.getValue();
                if (value instanceof Boolean) settings.addProperty(setting.getName(), (Boolean)value);
                else if (value instanceof Number) settings.addProperty(setting.getName(), (Number)value);
                else if (value != null) settings.addProperty(setting.getName(), String.valueOf(value));
            }
            saved.add("settings", settings);
            moduleData.add(module.getName(), saved);
        }
        root.add("modules", moduleData);

        JsonObject hud = new JsonObject();
        for (HudLayout.Element element : layout.getElements()) {
            JsonObject position = new JsonObject();
            position.addProperty("x", element.x);
            position.addProperty("y", element.y);
            position.addProperty("width", element.width);
            position.addProperty("height", element.height);
            hud.add(element.id, position);
        }
        root.add("hud", hud);
        storage.writeText(path, GSON.toJson(root));
    }

    private static void applySetting(Setting<?> setting, JsonElement value) {
        try {
            if (setting instanceof Setting.BooleanValue) {
                ((Setting.BooleanValue)setting).setValue(value.getAsBoolean());
            } else if (setting instanceof Setting.NumberValue) {
                ((Setting.NumberValue)setting).setValue(value.getAsFloat());
            } else if (setting instanceof Setting.ModeValue) {
                ((Setting.ModeValue)setting).setValue(value.getAsString());
            }
        } catch (RuntimeException ignored) {
            // Keep the validated default when a setting has an invalid saved value.
        }
    }
}
