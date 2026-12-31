package client.module;

/** Small typed settings; values are validated at assignment time. */
public abstract class Setting<T> {
    private final String name;
    private T value;

    protected Setting(String name, T initialValue) {
        this.name = name;
        this.value = initialValue;
    }

    public final String getName() { return name; }
    public final T getValue() { return value; }
    public final void setValue(T next) { value = validate(next); }
    protected abstract T validate(T next);

    public static final class BooleanValue extends Setting<Boolean> {
        public BooleanValue(String name, boolean value) { super(name, Boolean.valueOf(value)); }
        protected Boolean validate(Boolean next) { return next == null ? Boolean.FALSE : next; }
    }

    public static final class NumberValue extends Setting<Float> {
        private final float min;
        private final float max;
        public NumberValue(String name, float value, float min, float max) {
            super(name, Float.valueOf(value));
            this.min = min;
            this.max = max;
            setValue(Float.valueOf(value));
        }
        protected Float validate(Float next) {
            float v = next == null ? min : next.floatValue();
            return Float.valueOf(Math.max(min, Math.min(max, v)));
        }
        public float getMin() { return min; }
        public float getMax() { return max; }
    }

    public static final class ModeValue extends Setting<String> {
        private final String[] choices;
        public ModeValue(String name, String initial, String[] choices) {
            super(name, initial);
            this.choices = choices.clone();
            setValue(initial);
        }
        protected String validate(String next) {
            if (next != null) {
                for (int i = 0; i < choices.length; i++) {
                    if (choices[i].equals(next)) return next;
                }
            }
            return choices.length == 0 ? "" : choices[0];
        }
        public String[] getChoices() { return choices.clone(); }
    }
}
