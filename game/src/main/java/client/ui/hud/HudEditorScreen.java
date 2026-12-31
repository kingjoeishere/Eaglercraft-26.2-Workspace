package client.ui.hud;

import client.core.ClientBootstrap;
import client.integration.MinecraftHudCanvas;
import client.module.ClientModule;
import client.module.HudCanvas;
import client.ui.animation.AnimationUtil;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Drag-and-drop editor for the five requested on-screen widgets. */
public final class HudEditorScreen extends Screen {
    private static final int PANEL = 0xE6101722;
    private static final int TEXT = 0xFFF2F7FF;
    private static final int MUTED = 0xFF9BAFC4;
    private static final int ACCENT = 0xFF76D7F2;

    private final ClientBootstrap bootstrap;
    private final HudLayout layout;
    private String dragging;
    private float dragOffsetX, dragOffsetY;
    private final Map<String, AnimationUtil.Track> popTracks = new HashMap<String, AnimationUtil.Track>();
    private float clock;

    public HudEditorScreen(ClientBootstrap bootstrap) {
        super(Component.literal("Nexus HUD Editor"));
        this.bootstrap = bootstrap;
        this.layout = bootstrap.getHudLayout();
        for (HudLayout.Element element : layout.getElements()) {
            popTracks.put(element.id, new AnimationUtil.Track(1.0f));
        }
    }

    @Override
    protected void init() {
        for (HudLayout.Element element : layout.getElements()) {
            layout.move(element.id, element.x, element.y, this.width, this.height);
        }
    }

    @Override
    public void tick() {
        clock += 0.05f;
        for (AnimationUtil.Track track : popTracks.values()) track.update(0.05f, AnimationUtil.Curve.BACK_OUT);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        HudCanvas canvas = new MinecraftHudCanvas(graphics, this.font);
        canvas.roundedRect(12, 12, 248, this.height - 24, 12, 0xB8000000);
        canvas.roundedRect(13, 13, 246, this.height - 26, 11, PANEL);
        canvas.text("HUD EDITOR", 28, 39, TEXT, 1.0f);
        canvas.text("Drag widgets to position", 28, 57, MUTED, 0.9f);
        canvas.line(26, 70, 246, 70, 1, 0x665B7895);

        String[] ids = {"ArrayList", "Watermark", "Notifications", "TargetHUD", "Keystrokes"};
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            ClientModule module = bootstrap.getModules().get(id);
            float y = 86 + i * 46;
            if (module == null) continue;
            canvas.roundedRect(24, y, 220, 36, 7, module.isEnabled() ? 0xFF263F51 : 0xFF1A2530);
            canvas.text(id, 36, y + 22, module.isEnabled() ? TEXT : MUTED, 1.0f);
            canvas.roundedRect(202, y + 9, 30, 18, 9, module.isEnabled() ? 0xFF4A9BB4 : 0xFF3B4652);
            canvas.roundedRect(module.isEnabled() ? 219 : 205, y + 12, 12, 12, 6, 0xFFF4FAFF);
        }

        for (HudLayout.Element element : layout.getElements()) {
            ClientModule module = bootstrap.getModules().get(element.id);
            if (module == null || !module.isEnabled()) continue;
            AnimationUtil.Track track = popTracks.get(element.id);
            float scale = track == null ? 1.0f : 0.94f + 0.06f * track.getValue();
            float cx = element.x + element.width * 0.5f;
            float cy = element.y + element.height * 0.5f;
            graphics.pose().pushMatrix();
            graphics.pose().translate(cx, cy);
            graphics.pose().scale(scale, scale);
            graphics.pose().translate(-cx, -cy);
            canvas.roundedRect(element.x, element.y, element.width, element.height, 7,
                    element.id.equals(dragging) ? 0xDD31566D : 0xCC172331);
            canvas.line(element.x, element.y, element.x + element.width, element.y, 1,
                    AnimationUtil.pulseColor(ACCENT, 0xFFB4F0FF, clock, 0.55f));
            canvas.text(element.id, element.x + 9, element.y + 19, TEXT, 1.0f);
            canvas.text("DRAG", element.x + 9, element.y + element.height - 6, MUTED, 0.72f);
            graphics.pose().popMatrix();
        }

        if (layout.getGuideX() >= 0) canvas.line(layout.getGuideX(), 0, layout.getGuideX(), this.height, 1, ACCENT);
        if (layout.getGuideY() >= 0) canvas.line(0, layout.getGuideY(), this.width, layout.getGuideY(), 1, ACCENT);
        canvas.text("SNAP: ON     ESC: SAVE & CLOSE", 278, this.height - 22, MUTED, 0.9f);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float x=(float)event.x(), y=(float)event.y();
        String[] ids={"ArrayList","Watermark","Notifications","TargetHUD","Keystrokes"};
        for(int i=0;i<ids.length;i++) {
            float rowY=86+i*46;
            if(inside(x,y,24,rowY,220,36)) {
                if(x>=195) {
                    ClientModule module=bootstrap.getModules().get(ids[i]);
                    if(module!=null) {
                        module.toggle();
                        AnimationUtil.Track track=popTracks.get(ids[i]);
                        if(track!=null) track.animateTo(1.18f,0.18f);
                    }
                    return true;
                }
            }
        }
        for(HudLayout.Element element:layout.getElements()) {
            ClientModule module=bootstrap.getModules().get(element.id);
            if(module!=null && module.isEnabled() && inside(x,y,element.x,element.y,element.width,element.height)) {
                dragging=element.id;
                dragOffsetX=x-element.x;
                dragOffsetY=y-element.y;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if(dragging!=null) {
            layout.move(dragging,(float)event.x()-dragOffsetX,(float)event.y()-dragOffsetY,this.width,this.height);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if(dragging!=null) {
            dragging=null;
            bootstrap.getConfig().save();
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if(event.key()==256 || event.key()==344) { onClose(); return true; }
        return true;
    }

    @Override
    public void onClose() {
        bootstrap.getConfig().save();
        super.onClose();
    }

    private static boolean inside(float x,float y,float rx,float ry,float w,float h) {
        return x>=rx && y>=ry && x<rx+w && y<ry+h;
    }
}
