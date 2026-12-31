package client.ui.clickgui;

import client.core.ModuleManager;
import client.integration.MinecraftHudCanvas;
import client.module.ClientModule;
import client.module.HudCanvas;
import client.module.Setting;
import client.ui.animation.AnimationUtil;
import client.ui.hud.HudEditorScreen;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Native Eaglercraft ClickGUI; all drawing uses the game's retained GUI renderer. */
public final class ClickGuiScreen extends Screen {
    private static final int PANEL = 0xE6101722;
    private static final int TEXT = 0xFFF2F7FF;
    private static final int MUTED = 0xFF9BAFC4;
    private static final int ACCENT = 0xFF76D7F2;
    private final ModuleManager modules;
    private ClientModule.Category category = ClientModule.Category.COMBAT_HUD;
    private final Map<String, AnimationUtil.Track> rowTracks = new HashMap<String, AnimationUtil.Track>();
    private final Map<String, AnimationUtil.Track> rippleTracks = new HashMap<String, AnimationUtil.Track>();
    private final Map<String, AnimationUtil.Track> sliderTracks = new HashMap<String, AnimationUtil.Track>();
    private final AnimationUtil.Track entrance = new AnimationUtil.Track(0.0f);
    private final AnimationUtil.Track categoryEntrance = new AnimationUtil.Track(1.0f);
    private String search = "";
    private boolean searchFocused;
    private ClientModule listeningModule;
    private boolean listeningForKey;
    private float scroll;
    private float clock;
    private boolean categoryTransition;

    public ClickGuiScreen(ModuleManager modules) {
        super(Component.literal("Nexus Client"));
        this.modules = modules;
    }

    @Override
    protected void init() {
        entrance.animateTo(1.0f, 0.34f);
        for (ClientModule module : modules.getModules()) {
            if (!rowTracks.containsKey(module.getName())) rowTracks.put(module.getName(), new AnimationUtil.Track(1.0f));
            if (!rippleTracks.containsKey(module.getName())) rippleTracks.put(module.getName(), new AnimationUtil.Track(0.0f));
            for (Setting<?> setting : module.getSettings()) {
                if (setting instanceof Setting.NumberValue) {
                    Setting.NumberValue number = (Setting.NumberValue)setting;
                    String key = sliderKey(module, setting);
                    if (!sliderTracks.containsKey(key)) sliderTracks.put(key, new AnimationUtil.Track(
                            (number.getValue() - number.getMin()) / Math.max(0.001f, number.getMax() - number.getMin())));
                }
            }
        }
    }

    @Override
    public void tick() {
        float dt = AnimationUtil.clampDelta(0.05f);
        clock += dt;
        entrance.update(dt, AnimationUtil.Curve.BACK_OUT);
        categoryEntrance.update(dt, AnimationUtil.Curve.BACK_OUT);
        if (categoryTransition && !categoryEntrance.isRunning() && categoryEntrance.getValue() <= 0.001f) {
            categoryEntrance.animateTo(1.0f, 0.22f);
            categoryTransition = false;
        }
        for (AnimationUtil.Track track : rowTracks.values()) track.update(dt, AnimationUtil.Curve.OUT_EXPO);
        for (AnimationUtil.Track track : rippleTracks.values()) track.update(dt, AnimationUtil.Curve.OUT_EXPO);
        for (AnimationUtil.Track track : sliderTracks.values()) track.update(dt, AnimationUtil.Curve.OUT_EXPO);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        HudCanvas canvas = new MinecraftHudCanvas(graphics, this.font);
        float open = entrance.getValue();
        int pw = Math.min(680, this.width - 24), ph = Math.min(450, this.height - 24);
        float left = (this.width - pw) * 0.5f, top = (this.height - ph) * 0.5f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(this.width * 0.5f, this.height * 0.5f);
        graphics.pose().scale(0.94f + 0.06f * open, 0.94f + 0.06f * open);
        graphics.pose().translate(-this.width * 0.5f, -this.height * 0.5f);

        canvas.roundedRect(left, top, pw, ph, 14, 0x77000000);
        canvas.roundedRect(left + 1, top + 1, pw - 2, ph - 2, 13, PANEL);
        canvas.roundedRect(left + 1, top + 1, pw - 2, 60, 12, 0xE91B2B3C);
        canvas.line(left + 18, top + 60, left + pw - 18, top + 60, 1, 0x665B7895);
        canvas.text("NEXUS CLIENT", left + 22, top + 26, TEXT, 1.0f);
        canvas.text("FROST GLASS  /  " + category.name().replace('_', ' '), left + 22, top + 45, MUTED, 0.9f);

        float searchX = left + pw - 260;
        canvas.roundedRect(searchX, top + 16, 174, 28, 8, searchFocused ? 0xFF20394A : 0xFF0B121B);
        canvas.text(search.isEmpty() ? "Search modules..." : search, searchX + 10, top + 35,
                search.isEmpty() ? MUTED : TEXT, 0.9f);
        canvas.roundedRect(left + pw - 76, top + 16, 60, 28, 8, 0xFF29485D);
        canvas.text("HUD", left + pw - 58, top + 35, TEXT, 0.9f);

        float navX = left + 14, navY = top + 76, navW = 146, navH = ph - 92;
        canvas.roundedRect(navX, navY, navW, navH, 10, 0x99101924);
        ClientModule.Category[] cats = ClientModule.Category.values();
        for (int i = 0; i < cats.length; i++) {
            float y = navY + 8 + i * 38;
            boolean selected = cats[i] == category;
            float stagger = AnimationUtil.backOut(AnimationUtil.clamp01((open - i * 0.075f) / 0.55f));
            float slide = (1.0f - stagger) * 18.0f + (selected ? (1.0f - categoryEntrance.getValue()) * 8.0f : 0.0f);
            canvas.roundedRect(navX + 8 + slide, y, navW - 16, 35, 7, selected ? 0xFF29475B : 0x00101924);
            canvas.text(cats[i].name().replace('_', ' '), navX + 17 + slide, y + 22, selected ? ACCENT : MUTED, 0.9f);
        }

        float listX = left + 174, listY = navY, listW = pw - 188, listH = navH;
        canvas.roundedRect(listX, listY, listW, listH, 10, 0x77101924);
        canvas.pushClip(listX + 2, listY + 2, listW - 4, listH - 4);
        List<ClientModule> entries = modules.getByCategory(category);
        float rowY = listY + 10 - scroll;
        String needle = search.toLowerCase();
        for (ClientModule module : entries) {
            boolean match = needle.isEmpty() || module.getName().toLowerCase().contains(needle)
                    || module.getDescription().toLowerCase().contains(needle);
            AnimationUtil.Track track = rowTracks.get(module.getName());
            if (track == null) { track = new AnimationUtil.Track(match ? 1.0f : 0.0f); rowTracks.put(module.getName(), track); }
            if (match && !track.isRunning() && track.getValue() < 0.999f) track.animateTo(1.0f, 0.18f);
            if (!match && !track.isRunning() && track.getValue() > 0.001f) track.animateTo(0.0f, 0.18f);
            float visible = track.getValue();
            if (visible < 0.015f) continue;
            float h = 68.0f, y = rowY + (1.0f - visible) * 6.0f;
            canvas.roundedRect(listX + 10, y, listW - 20, h - 5, 8, (Math.round(visible * 190) << 24) | 0x001D2A38);
            canvas.text(module.getName(), listX + 22, y + 18, TEXT, 1.0f);
            canvas.text(module.getDescription(), listX + 22, y + 34, MUTED, 0.78f);

            float sx = listX + listW - 54;
            canvas.roundedRect(sx, y + 9, 34, 18, 9, module.isEnabled() ? 0xFF4A9BB4 : 0xFF3B4652);
            canvas.roundedRect(module.isEnabled() ? sx + 19 : sx + 3, y + 12, 12, 12, 6, 0xFFF4FAFF);
            AnimationUtil.Track ripple = rippleTracks.get(module.getName());
            if (ripple != null && ripple.getValue() > 0.02f) {
                int alpha = Math.max(0, Math.min(90, Math.round((1.0f-ripple.getValue())*90)));
                canvas.roundedRect(sx - 3, y + 6, 40, 24, 12, (alpha << 24) | 0x0076D7F2);
            }
            canvas.roundedRect(sx - 58, y + 8, 48, 20, 6, 0xFF263747);
            canvas.text(listeningModule == module ? "PRESS" : keyName(module.getKeybind()),
                    sx - 53, y + 22, listeningModule == module ? ACCENT : MUTED, 0.78f);

            int settingIndex = 0;
            float settingX = listX + 22;
            for (Setting<?> setting : module.getSettings()) {
                // Animation is exposed as a normal per-module mode control.
                if (settingIndex >= 3) break;
                float controlX = settingX + settingIndex * Math.max(120, (listW - 190) / 3.0f);
                if (setting instanceof Setting.NumberValue) {
                    Setting.NumberValue number = (Setting.NumberValue)setting;
                    float bx = controlX, by = y + 57, bw = 88;
                    canvas.text(setting.getName(), bx, y + 49, MUTED, 0.70f);
                    canvas.roundedRect(bx, by, bw, 4, 2, 0xFF3A4A58);
                    AnimationUtil.Track slider = sliderTracks.get(sliderKey(module, setting));
                    float fraction = slider == null ? (number.getValue() - number.getMin()) / Math.max(0.001f, number.getMax() - number.getMin()) : slider.getValue();
                    canvas.roundedRect(bx, by, bw * fraction, 4, 2, ACCENT);
                    canvas.roundedRect(bx + bw * fraction - 3, by - 3, 7, 10, 4, TEXT);
                } else if (setting instanceof Setting.ModeValue) {
                    Setting.ModeValue mode = (Setting.ModeValue)setting;
                    canvas.text(setting.getName(), controlX, y + 49, MUTED, 0.70f);
                    canvas.roundedRect(controlX, y + 53, 102, 17, 5, 0xFF263747);
                    canvas.text(mode.getValue(), controlX + 6, y + 66, TEXT, 0.72f);
                } else if (setting instanceof Setting.BooleanValue) {
                    Setting.BooleanValue bool = (Setting.BooleanValue)setting;
                    canvas.text(setting.getName() + ": " + (bool.getValue() ? "ON" : "OFF"), controlX, y + 64,
                            bool.getValue() ? ACCENT : MUTED, 0.72f);
                }
                settingIndex++;
            }
            rowY += h * visible;
            if (rowY > listY + listH + 40) break;
        }
        canvas.popClip();
        canvas.text(listeningForKey ? "Press any key to bind  •  ESC cancels" :
                "Right Shift: close  •  Click toggles  •  Click sliders/modes to change settings",
                left + 20, top + ph - 13, MUTED, 0.76f);
        graphics.pose().popMatrix();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        float x=(float)event.x(), y=(float)event.y();
        float pw=Math.min(680,this.width-24), ph=Math.min(450,this.height-24);
        float left=(this.width-pw)*0.5f, top=(this.height-ph)*0.5f;
        if(inside(x,y,left+pw-76,top+16,60,28)) {
            this.minecraft.gui.setScreen(new HudEditorScreen(this.minecraft.clientBootstrap));
            return true;
        }
        float searchX=left+pw-260;
        searchFocused=inside(x,y,searchX,top+16,174,28);
        if(searchFocused) return true;
        float navX=left+14, navY=top+76;
        ClientModule.Category[] cats=ClientModule.Category.values();
        for(int i=0;i<cats.length;i++) {
            float cy=navY+8+i*38;
            if(inside(x,y,navX+8,cy,navW(),35)) {
                category=cats[i]; scroll=0; categoryEntrance.animateTo(0.0f,0.08f); categoryTransition=true; return true;
            }
        }
        float listX=left+174,listY=navY,listW=pw-188;
        float rowY=listY+10-scroll;
        for(ClientModule module:modules.getByCategory(category)) {
            boolean match=search.isEmpty()||module.getName().toLowerCase().contains(search.toLowerCase())
                    ||module.getDescription().toLowerCase().contains(search.toLowerCase());
            AnimationUtil.Track track=rowTracks.get(module.getName());
            float visible=track==null?(match?1:0):track.getValue();
            if(visible<0.015f) continue;
            float h=68*visible, ry=rowY+(1-visible)*6;
            if(inside(x,y,listX+10,ry,listW-20,73)) {
                float sx=listX+listW-54;
                if(x>=sx-58 && x<sx-10 && y<ry+31) {
                    listeningModule=module; listeningForKey=true; searchFocused=false; return true;
                }
                int settingIndex=0;
                float settingX=listX+22;
                for(Setting<?> setting:module.getSettings()) {
                    // Include the required Animation mode alongside other settings.
                    if(settingIndex>=3) break;
                    float controlX=settingX+settingIndex*Math.max(120,(listW-190)/3.0f);
                    if(y>=ry+45 && y<=ry+73 && x>=controlX && x<=controlX+106) {
                        if(setting instanceof Setting.NumberValue) {
                            Setting.NumberValue number=(Setting.NumberValue)setting;
                            float t=AnimationUtil.clamp01((x-controlX)/88.0f);
                            number.setValue(number.getMin()+(number.getMax()-number.getMin())*t);
                            AnimationUtil.Track slider = sliderTracks.get(sliderKey(module, setting));
                            if (slider != null) slider.animateTo(t, 0.16f);
                        } else if(setting instanceof Setting.ModeValue) {
                            Setting.ModeValue mode=(Setting.ModeValue)setting;
                            String[] choices=mode.getChoices();
                            for(int i=0;i<choices.length;i++) if(choices[i].equals(mode.getValue())) {
                                mode.setValue(choices[(i+1)%choices.length]); break;
                            }
                        } else if(setting instanceof Setting.BooleanValue) {
                            Setting.BooleanValue bool=(Setting.BooleanValue)setting;
                            bool.setValue(!bool.getValue());
                        }
                        this.minecraft.clientBootstrap.getConfig().save();
                        return true;
                    }
                    settingIndex++;
                }
                if(x>=sx-2 && y<=ry+32) {
                    module.toggle();
                    AnimationUtil.Track ripple=rippleTracks.get(module.getName());
                    if(ripple!=null) ripple.animateTo(1.0f,0.24f);
                } else {
                    module.toggle();
                    AnimationUtil.Track ripple=rippleTracks.get(module.getName());
                    if(ripple!=null) ripple.animateTo(1.0f,0.24f);
                }
                this.minecraft.clientBootstrap.getConfig().save();
                return true;
            }
            rowY+=68*visible;
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double x,double y,double scrollX,double scrollY) {
        scroll=Math.max(0.0f,Math.min(1800.0f,scroll-(float)scrollY*32.0f));
        return true;
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if(listeningForKey) return true;
        if(searchFocused && event.codepoint()>=32 && event.codepoint()<127 && search.length()<32) {
            search+=(char)event.codepoint();
            refreshSearchTracks();
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if(listeningForKey && listeningModule!=null) {
            if(event.key()==256) { listeningForKey=false; listeningModule=null; return true; }
            if(event.key()!=0) {
                listeningModule.setKeybind(event.key());
                listeningForKey=false; listeningModule=null;
                this.minecraft.clientBootstrap.getConfig().save();
                return true;
            }
        }
        if(searchFocused && event.key()==259 && !search.isEmpty()) {
            search=search.substring(0,search.length()-1);
            refreshSearchTracks();
            return true;
        }
        if(event.key()==344 || event.key()==256) { onClose(); return true; }
        return true;
    }

    @Override
    public void onClose() {
        this.minecraft.clientBootstrap.getConfig().save();
        super.onClose();
    }

    private void refreshSearchTracks() {
        for (ClientModule module : modules.getByCategory(category)) {
            AnimationUtil.Track track = rowTracks.get(module.getName());
            if (track != null) {
                boolean match = search.isEmpty() || module.getName().toLowerCase().contains(search.toLowerCase())
                        || module.getDescription().toLowerCase().contains(search.toLowerCase());
                track.animateTo(match ? 1.0f : 0.0f, 0.18f);
            }
        }
    }

    private static String sliderKey(ClientModule module, Setting<?> setting) {
        return module.getName() + ":" + setting.getName();
    }

    private static float navW() { return 130.0f; }
    private static boolean inside(float x,float y,float rx,float ry,float w,float h) {
        return x>=rx && y>=ry && x<rx+w && y<ry+h;
    }
    private static String keyName(int key) {
        if(key==0) return "NONE";
        if(key==344) return "RSHIFT";
        if(key>=65 && key<=90) return Character.toString((char)key);
        return "KEY "+key;
    }
}
