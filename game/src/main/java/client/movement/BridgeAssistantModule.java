package client.movement;

import client.module.ClientModule;
import client.module.HudCanvas;
import client.module.Setting;

/**
 * Visual-only bridge planning helper.
 *
 * This module never changes player rotation, selects items, or places blocks.
 * A future game adapter may feed the local snapshot through setPlayerSnapshot.
 * The current renderer uses the supported HUD canvas; a true world-space 3D
 * renderer hook is not exposed by the current ClientModule API.
 */
public final class BridgeAssistantModule extends ClientModule {
    private final Setting.ModeValue bridgeMode = new Setting.ModeValue(
            "Mode", "Normal", new String[] {"Normal", "GodBridge", "TellyBridge"});
    private final Setting.ModeValue motionType = new Setting.ModeValue(
            "Motion", "Smooth", new String[] {"Smooth", "Linear", "Snap"});
    private final Setting.NumberValue placeDelayMs = new Setting.NumberValue(
            "Delay (ms)", 50.0f, 0.0f, 250.0f);
    private final Setting.NumberValue smoothSpeed = new Setting.NumberValue(
            "Smooth Speed", 12.0f, 1.0f, 30.0f);
    private final Setting.BooleanValue keepY = new Setting.BooleanValue("Keep Y", false);
    private final Setting.BooleanValue renderPreview = new Setting.BooleanValue("Preview", true);

    private double playerX;
    private double playerY;
    private double playerZ;
    private float playerYaw;
    private float playerPitch;
    private float currentYaw;
    private float currentPitch;
    private float previewAlpha;
    private float deltaTime;
    private boolean hasSnapshot;
    private boolean onGround;
    private int targetX;
    private int targetY;
    private int targetZ;

    public BridgeAssistantModule() {
        super("BridgeAssistant", "Visual bridge planning preview; no automated placement or rotation.",
                Category.MOVEMENT, 0);
        addSetting(bridgeMode);
        addSetting(motionType);
        addSetting(placeDelayMs);
        addSetting(smoothSpeed);
        addSetting(keepY);
        addSetting(renderPreview);
    }

    /** Called by a local-player adapter when a world snapshot is available. */
    public void setPlayerSnapshot(double x, double y, double z, float yaw, float pitch, boolean grounded) {
        playerX = x;
        playerY = y;
        playerZ = z;
        playerYaw = yaw;
        playerPitch = pitch;
        onGround = grounded;
        hasSnapshot = true;
    }

    @Override
    public void onEnable() {
        currentYaw = playerYaw;
        currentPitch = playerPitch;
        previewAlpha = 0.0f;
    }

    @Override
    public void onDisable() {
        previewAlpha = 0.0f;
        hasSnapshot = false;
    }

    @Override
    public void onTick(float dt) {
        deltaTime = Math.max(0.0f, Math.min(dt, 0.05f));
        float alphaTarget = renderPreview.getValue().booleanValue() && hasSnapshot ? 1.0f : 0.0f;
        previewAlpha += (alphaTarget - previewAlpha) * Math.min(1.0f, deltaTime * 10.0f);
        if (!hasSnapshot) return;

        double y = keepY.getValue().booleanValue()
                ? Math.floor(playerY) - 1.0 : Math.floor(playerY - 1.0);
        targetX = (int)Math.floor(playerX);
        targetY = (int)y;
        targetZ = (int)Math.floor(playerZ);

        float baseYaw = playerYaw + 180.0f;
        float desiredYaw = baseYaw;
        float desiredPitch = 79.0f;
        String mode = bridgeMode.getValue();
        if ("GodBridge".equals(mode)) {
            desiredYaw = baseYaw + 45.0f;
            desiredPitch = 76.5f;
        } else if ("TellyBridge".equals(mode)) {
            desiredPitch = onGround ? 45.0f : 81.0f;
        }

        String motion = motionType.getValue();
        if ("Snap".equals(motion)) {
            currentYaw = desiredYaw;
            currentPitch = desiredPitch;
        } else {
            float speed = smoothSpeed.getValue().floatValue();
            float factor = "Linear".equals(motion)
                    ? Math.min(1.0f, speed * deltaTime * 0.1f)
                    : 1.0f - (float)Math.exp(-speed * deltaTime);
            currentYaw = lerpAngle(currentYaw, desiredYaw, factor);
            currentPitch += (desiredPitch - currentPitch) * factor;
        }
    }

    @Override
    public void onHudRender(HudCanvas canvas, float dt) {
        if (!renderPreview.getValue().booleanValue() || !hasSnapshot || previewAlpha <= 0.02f) return;
        int alpha = Math.max(0, Math.min(220, (int)(previewAlpha * 220.0f)));
        int panel = (alpha << 24) | 0x00101822;
        int edge = (alpha << 24) | 0x0076D7F2;
        float x = 12.0f;
        float y = canvas.getScreenHeight() - 94.0f;
        canvas.roundedRect(x, y, 190.0f, 78.0f, 7.0f, panel);
        canvas.roundedRect(x, y, 3.0f, 78.0f, 1.5f, edge);
        canvas.text("BRIDGE PREVIEW", x + 11.0f, y + 16.0f, 0xFFF2F7FF, 0.82f);
        canvas.text(bridgeMode.getValue() + "  /  " + motionType.getValue(),
                x + 11.0f, y + 32.0f, 0xFF9BAFC4, 0.76f);
        canvas.text("TARGET  " + targetX + "  " + targetY + "  " + targetZ,
                x + 11.0f, y + 48.0f, 0xFFF2F7FF, 0.76f);
        canvas.text("ROTATION PREVIEW  " + (int)currentYaw + " / " + (int)currentPitch,
                x + 11.0f, y + 64.0f, 0xFF9BAFC4, 0.68f);
    }

    private static float lerpAngle(float start, float end, float t) {
        float diff = ((end - start + 540.0f) % 360.0f) - 180.0f;
        return start + diff * t;
    }

    public float getPreviewAlpha() { return previewAlpha; }
    public float getPreviewYaw() { return currentYaw; }
    public float getPreviewPitch() { return currentPitch; }
    public float getPlacementDelayMs() { return placeDelayMs.getValue().floatValue(); }
}
