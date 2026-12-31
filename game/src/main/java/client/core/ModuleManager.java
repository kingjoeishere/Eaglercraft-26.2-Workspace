package client.core;

import client.module.ClientModule;
import client.module.HudCanvas;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Explicit registration and lifecycle dispatch; no reflection or event-bus scanning. */
public final class ModuleManager {
    private final List<ClientModule> modules = new ArrayList<ClientModule>();

    public void register(ClientModule module) {
        if (module == null) throw new IllegalArgumentException("module");
        if (get(module.getName()) != null) throw new IllegalArgumentException("Duplicate module: " + module.getName());
        modules.add(module);
    }

    public ClientModule get(String name) {
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (module.getName().equalsIgnoreCase(name)) return module;
        }
        return null;
    }

    public List<ClientModule> getModules() {
        return Collections.unmodifiableList(modules);
    }

    public List<ClientModule> getByCategory(ClientModule.Category category) {
        List<ClientModule> result = new ArrayList<ClientModule>();
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (module.getCategory() == category) result.add(module);
        }
        return result;
    }

    public void onKeyPressed(int keyCode) {
        if (keyCode <= 0) return;
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (module.getKeybind() == keyCode) module.toggle();
        }
    }

    public void tick(float deltaTime) {
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (module.isEnabled()) module.onTick(deltaTime);
        }
    }

    public void renderHud(HudCanvas canvas, float deltaTime) {
        for (int i = 0; i < modules.size(); i++) {
            ClientModule module = modules.get(i);
            if (module.isEnabled()) module.onHudRender(canvas, deltaTime);
        }
    }

    public void disableAll() {
        for (int i = 0; i < modules.size(); i++) modules.get(i).setEnabled(false);
    }
}
