package com.nova.client;

import com.google.gson.*;
import com.nova.client.account.Accounts;
import com.nova.client.module.Module;
import com.nova.client.util.Links;
import com.nova.client.module.ModuleManager;
import com.nova.client.waypoint.Waypoint;
import com.nova.client.waypoint.WaypointStore;
import com.nova.client.setting.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("fadevisual.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private Config() {}

    public static void save() {
        JsonObject root = new JsonObject();
        for (Module m : ModuleManager.all()) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            for (Setting s : m.settings) {
                if (s instanceof BoolSetting b) o.addProperty(s.name, b.value);
                else if (s instanceof NumSetting n) o.addProperty(s.name, n.value);
                else if (s instanceof ModeSetting md) o.addProperty(s.name, md.get());
            }
            root.add(m.name, o);
        }
        JsonArray acc = new JsonArray();
        for (String n : Accounts.NAMES) acc.add(n);
        root.add("_accounts", acc);
        JsonArray wps = new JsonArray();
        for (Waypoint w : WaypointStore.LIST) {
            JsonObject o = new JsonObject();
            o.addProperty("name", w.name);
            o.addProperty("x", w.x);
            o.addProperty("y", w.y);
            o.addProperty("z", w.z);
            o.addProperty("dim", w.dim);
            o.addProperty("server", w.server);
            o.addProperty("visible", w.visible);
            wps.add(o);
        }
        root.add("_waypoints", wps);
        JsonObject links = new JsonObject();
        for (var en : Links.MAP.entrySet()) links.addProperty(en.getKey(), en.getValue());
        root.add("_links", links);
        try {
            Files.writeString(FILE, GSON.toJson(root));
        } catch (IOException ignored) {}
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
            if (root.has("_links")) {
                JsonObject lo = root.getAsJsonObject("_links");
                for (String k : Links.MAP.keySet()) if (lo.has(k)) Links.MAP.put(k, lo.get(k).getAsString());
            }
            if (root.has("_waypoints")) {
                WaypointStore.LIST.clear();
                for (JsonElement e : root.getAsJsonArray("_waypoints")) {
                    JsonObject o = e.getAsJsonObject();
                    Waypoint w = new Waypoint(o.get("name").getAsString(), o.get("x").getAsInt(), o.get("y").getAsInt(),
                            o.get("z").getAsInt(), o.get("dim").getAsString(), o.get("server").getAsString());
                    if (o.has("visible")) w.visible = o.get("visible").getAsBoolean();
                    WaypointStore.LIST.add(w);
                }
            }
            if (root.has("_accounts")) {
                Accounts.NAMES.clear();
                for (JsonElement e : root.getAsJsonArray("_accounts")) Accounts.NAMES.add(e.getAsString());
            }
            for (Module m : ModuleManager.all()) {
                if (!root.has(m.name)) continue;
                JsonObject o = root.getAsJsonObject(m.name);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                for (Setting s : m.settings) {
                    if (!o.has(s.name)) continue;
                    JsonElement e = o.get(s.name);
                    if (s instanceof BoolSetting b) b.value = e.getAsBoolean();
                    else if (s instanceof NumSetting n) n.set(e.getAsDouble());
                    else if (s instanceof ModeSetting md) md.set(e.getAsString());
                }
            }
        } catch (Exception ignored) {}
    }
}
