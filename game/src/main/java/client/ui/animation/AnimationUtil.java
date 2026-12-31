package client.ui.animation;

/** Frame-rate independent animation helpers; safe for TeaVM (no timers or threads). */
public final class AnimationUtil {
    private AnimationUtil() {}

    public static float clampDelta(float deltaTime) {
        if (deltaTime < 0.0f) return 0.0f;
        return Math.min(deltaTime, 0.05f);
    }

    public static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    public static float linear(float t) { return clamp01(t); }

    public static float lerp(float from, float to, float amount) {
        return from + (to - from) * clamp01(amount);
    }

    public static int pulseColor(int firstArgb, int secondArgb, float timeSeconds, float cyclesPerSecond) {
        float phase = (float)(0.5 - 0.5 * Math.cos(timeSeconds * cyclesPerSecond * Math.PI * 2.0));
        int a = mixChannel((firstArgb >>> 24) & 255, (secondArgb >>> 24) & 255, phase);
        int r = mixChannel((firstArgb >>> 16) & 255, (secondArgb >>> 16) & 255, phase);
        int g = mixChannel((firstArgb >>> 8) & 255, (secondArgb >>> 8) & 255, phase);
        int b = mixChannel(firstArgb & 255, secondArgb & 255, phase);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int mixChannel(int from, int to, float t) {
        return Math.max(0, Math.min(255, Math.round(from + (to - from) * t)));
    }

    public static float cubicBezier(float t, float x1, float y1, float x2, float y2) {
        // Solve the x curve with bounded Newton iterations, then evaluate y.
        t = clamp01(t);
        float u = t;
        for (int i = 0; i < 6; i++) {
            float x = bezier(u, x1, x2);
            float dx = bezierDerivative(u, x1, x2);
            if (Math.abs(dx) < 0.0001f) break;
            u = clamp01(u - (x - t) / dx);
        }
        return bezier(u, y1, y2);
    }

    private static float bezier(float t, float p1, float p2) {
        float inv = 1.0f - t;
        return 3.0f * inv * inv * t * p1 + 3.0f * inv * t * t * p2 + t * t * t;
    }

    private static float bezierDerivative(float t, float p1, float p2) {
        float inv = 1.0f - t;
        return 3.0f * inv * inv * p1 + 6.0f * inv * t * (p2 - p1)
                + 3.0f * t * t * (1.0f - p2);
    }

    public static float cubicBezier(float t) { return cubicBezier(t, 0.22f, 1.0f, 0.36f, 1.0f); }

    public static float outExpo(float t) {
        t = clamp01(t);
        return t >= 1.0f ? 1.0f : 1.0f - (float)Math.pow(2.0, -10.0 * t);
    }

    public static float springEase(float t) {
        t = clamp01(t);
        return 1.0f - (float)(Math.exp(-8.0 * t) * (Math.cos(11.0 * t) + (8.0 / 11.0) * Math.sin(11.0 * t)));
    }

    public static float backOut(float t) {
        t = clamp01(t);
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        float x = t - 1.0f;
        return 1.0f + c3 * x * x * x + c1 * x * x;
    }

    /** Critically damped-style spring step. velocity is updated in place. */
    public static float spring(float value, float target, float[] velocity,
                               float deltaTime, float stiffness, float damping) {
        if (velocity == null || velocity.length == 0) return target;
        float dt = clampDelta(deltaTime);
        float acceleration = (target - value) * stiffness - velocity[0] * damping;
        velocity[0] += acceleration * dt;
        return value + velocity[0] * dt;
    }

    public static final class Track {
        private float value;
        private float start;
        private float target;
        private float elapsed;
        private float duration;
        private boolean running;

        public Track(float initialValue) {
            value = initialValue;
            start = initialValue;
            target = initialValue;
        }

        public void animateTo(float next, float seconds) {
            if (next == target && running) return;
            start = value;
            target = next;
            elapsed = 0.0f;
            duration = Math.max(0.001f, seconds);
            running = true;
        }

        public float update(float deltaTime, Curve curve) {
            if (!running) return value;
            elapsed += clampDelta(deltaTime);
            float t = clamp01(elapsed / duration);
            float eased;
            switch (curve) {
                case OUT_EXPO: eased = outExpo(t); break;
                case BACK_OUT: eased = backOut(t); break;
                case SPRING: eased = springEase(t); break;
                case CUBIC: eased = cubicBezier(t, 0.22f, 1.0f, 0.36f, 1.0f); break;
                default: eased = t; break;
            }
            value = start + (target - start) * eased;
            if (t >= 1.0f) {
                value = target;
                running = false;
            }
            return value;
        }

        public float getValue() { return value; }
        public boolean isRunning() { return running; }
    }

    public enum Curve { LINEAR, CUBIC, OUT_EXPO, BACK_OUT, SPRING }
}
