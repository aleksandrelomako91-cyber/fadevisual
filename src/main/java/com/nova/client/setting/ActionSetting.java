package com.nova.client.setting;

/** A button in the menu that runs an action when clicked. */
public class ActionSetting extends Setting {
    public final Runnable run;
    public ActionSetting(String name, Runnable run) { super(name); this.run = run; }
}
