package com.nova.client.setting;

import java.util.Locale;

public class NumSetting extends Setting {
    public final double min, max, step;
    public double value;

    public NumSetting(String name, double def, double min, double max, double step) {
        super(name);
        this.min = min; this.max = max; this.step = step;
        set(def);
    }

    public void set(double v) {
        v = Math.max(min, Math.min(max, v));
        if (step > 0) v = Math.round((v - min) / step) * step + min;
        value = Math.max(min, Math.min(max, v));
    }

    public int asInt() { return (int) Math.round(value); }

    public String display() {
        if (step >= 1) return String.valueOf(asInt());
        if (step >= 0.1) return String.format(Locale.ROOT, "%.1f", value);
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
