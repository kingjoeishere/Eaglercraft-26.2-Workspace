package client.ui.hud;

import client.ui.animation.AnimationUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Bounded notification queue. Expired entries are removed during the frame update. */
public final class NotificationManager {
    public static final class Toast {
        public final String title;
        public final String message;
        public final long lifetimeMillis;
        private long ageMillis;
        private final AnimationUtil.Track progress = new AnimationUtil.Track(0.0f);

        private Toast(String title, String message, long lifetimeMillis) {
            this.title=title; this.message=message;
            this.lifetimeMillis=Math.max(500L, lifetimeMillis);
            progress.animateTo(1.0f, 0.22f);
        }
        public float getProgress() { return progress.getValue(); }
        public float getAgeRatio() { return Math.min(1.0f, (float)ageMillis / (float)lifetimeMillis); }
    }

    private final List<Toast> toasts = new ArrayList<Toast>();
    private final int capacity;

    public NotificationManager(int capacity) { this.capacity = Math.max(1, capacity); }

    public void push(String title, String message, long lifetimeMillis) {
        while (toasts.size() >= capacity) toasts.remove(0);
        toasts.add(new Toast(title == null ? "" : title, message == null ? "" : message, lifetimeMillis));
    }

    public void update(float deltaTime) {
        float dt = AnimationUtil.clampDelta(deltaTime);
        long millis = (long)(dt * 1000.0f);
        for (int i=toasts.size()-1;i>=0;i--) {
            Toast toast = toasts.get(i);
            toast.ageMillis += millis;
            toast.progress.update(dt, AnimationUtil.Curve.OUT_EXPO);
            if (toast.ageMillis >= toast.lifetimeMillis) toasts.remove(i);
        }
    }

    public List<Toast> getToasts() { return Collections.unmodifiableList(toasts); }
    public void clear() { toasts.clear(); }
}
