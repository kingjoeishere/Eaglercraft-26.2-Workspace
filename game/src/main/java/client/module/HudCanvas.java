package client.module;

/**
 * Rendering boundary. Implement this with the Eaglercraft GUI/WebGL pipeline;
 * keeping modules dependent on this interface avoids desktop LWJGL calls.
 */
public interface HudCanvas {
    void roundedRect(float x, float y, float width, float height, float radius, int argb);
    void text(String value, float x, float y, int argb, float scale);
    void line(float x1, float y1, float x2, float y2, float thickness, int argb);
    void pushClip(float x, float y, float width, float height);
    void popClip();
    int getScreenWidth();
    int getScreenHeight();
}
