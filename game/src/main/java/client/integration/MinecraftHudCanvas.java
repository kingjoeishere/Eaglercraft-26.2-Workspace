package client.integration;

import client.module.HudCanvas;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

/** Adapts the module HUD API to Eaglercraft's retained GUI render-state pipeline. */
public final class MinecraftHudCanvas implements HudCanvas {
    private final GuiGraphicsExtractor graphics;
    private final Font font;

    public MinecraftHudCanvas(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
    }

    @Override
    public void roundedRect(float x, float y, float width, float height, float radius, int argb) {
        int left = Math.round(x);
        int top = Math.round(y);
        int right = left + Math.max(0, Math.round(width));
        int bottom = top + Math.max(0, Math.round(height));
        int r = Math.max(0, Math.min(Math.round(radius), Math.min(right - left, bottom - top) / 2));
        if (r == 0) {
            graphics.fill(left, top, right, bottom, argb);
            return;
        }
        graphics.fill(left + r, top, right - r, bottom, argb);
        for (int row = 0; row < r; row++) {
            float dy = r - row - 0.5f;
            int inset = Math.max(0, Math.round(r - (float)Math.sqrt(Math.max(0.0f, r * r - dy * dy))));
            graphics.fill(left + inset, top + row, right - inset, top + row + 1, argb);
            graphics.fill(left + inset, bottom - row - 1, right - inset, bottom - row, argb);
        }
        graphics.fill(left, top + r, left + r, bottom - r, argb);
        graphics.fill(right - r, top + r, right, bottom - r, argb);
    }

    @Override
    public void text(String value, float x, float y, int argb, float scale) {
        if (value == null) return;
        if (scale <= 0.0f || Math.abs(scale - 1.0f) < 0.001f) {
            graphics.text(font, value, Math.round(x), Math.round(y), argb);
            return;
        }
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.text(font, value, 0, 0, argb);
        graphics.pose().popMatrix();
    }

    @Override
    public void line(float x1, float y1, float x2, float y2, float thickness, int argb) {
        int x = Math.round(x1);
        int y = Math.round(y1);
        int endX = Math.round(x2);
        int endY = Math.round(y2);
        int dx = Math.abs(endX - x);
        int sx = x < endX ? 1 : -1;
        int dy = -Math.abs(endY - y);
        int sy = y < endY ? 1 : -1;
        int error = dx + dy;
        int half = Math.max(0, Math.round(thickness * 0.5f));
        while (true) {
            graphics.fill(x - half, y - half, x + half + 1, y + half + 1, argb);
            if (x == endX && y == endY) break;
            int twice = error * 2;
            if (twice >= dy) { error += dy; x += sx; }
            if (twice <= dx) { error += dx; y += sy; }
        }
    }

    @Override
    public void pushClip(float x, float y, float width, float height) {
        graphics.enableScissor(Math.round(x), Math.round(y),
                Math.round(x + width), Math.round(y + height));
    }

    @Override
    public void popClip() {
        graphics.disableScissor();
    }

    @Override
    public int getScreenWidth() { return graphics.guiWidth(); }

    @Override
    public int getScreenHeight() { return graphics.guiHeight(); }
}
