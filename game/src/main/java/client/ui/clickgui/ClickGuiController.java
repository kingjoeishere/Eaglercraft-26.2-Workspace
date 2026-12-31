package client.ui.clickgui;

import client.module.ClientModule;
import client.core.ModuleManager;
import client.ui.animation.AnimationUtil;
import java.util.ArrayList;
import java.util.List;

/** State/controller layer for the animated ClickGUI; rendering stays in the game adapter. */
public final class ClickGuiController {
    private final ModuleManager modules;
    private ClientModule.Category category = ClientModule.Category.COMBAT_HUD;
    private String query = "";
    private final AnimationUtil.Track openProgress = new AnimationUtil.Track(0.0f);

    public ClickGuiController(ModuleManager modules) { this.modules = modules; }

    public void setOpen(boolean open) {
        openProgress.animateTo(open ? 1.0f : 0.0f, 0.24f);
    }

    public float update(float deltaTime) {
        return openProgress.update(deltaTime, AnimationUtil.Curve.BACK_OUT);
    }

    public float getOpenProgress() { return openProgress.getValue(); }
    public boolean isVisible() { return openProgress.getValue() > 0.001f; }
    public void setCategory(ClientModule.Category next) { if (next != null) category = next; }
    public ClientModule.Category getCategory() { return category; }
    public void setSearch(String value) { query = value == null ? "" : value.trim().toLowerCase(); }
    public String getSearch() { return query; }

    public List<ClientModule> getVisibleModules() {
        List<ClientModule> result = new ArrayList<ClientModule>();
        List<ClientModule> source = modules.getByCategory(category);
        for (int i = 0; i < source.size(); i++) {
            ClientModule module = source.get(i);
            if (query.length() == 0 || module.getName().toLowerCase().contains(query)
                    || module.getDescription().toLowerCase().contains(query)) result.add(module);
        }
        return result;
    }
}
