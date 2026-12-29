package com.nova.client.setting;

public class ModeSetting extends Setting {
    public final String[] modes;
    public int index;

    public ModeSetting(String name, int defIndex, String... modes) {
        super(name);
        this.modes = modes;
        this.index = defIndex;
    }

    public String get() { return modes[index]; }
    public void next() { index = (index + 1) % modes.length; }
    public void prev() { index = (index - 1 + modes.length) % modes.length; }
    public void set(String m) {
        for (int i = 0; i < modes.length; i++) if (modes[i].equalsIgnoreCase(m)) { index = i; return; }
    }
}
