package com.nova.client.waypoint;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import java.util.ArrayList;
import java.util.List;

public final class WaypointStore {
    public static final List<Waypoint> LIST = new ArrayList<>();

    private WaypointStore() {}

    public static String server(Minecraft mc) {
        ServerData sd = mc.getCurrentServer();
        return sd != null ? sd.ip : "single";
    }

    public static String dim(Minecraft mc) {
        return mc.level == null ? "" : mc.level.dimension().toString();
    }

    public static Waypoint addHere(Minecraft mc, String name) {
        if (mc.player == null || mc.level == null) return null;
        String server = server(mc), dim = dim(mc);
        if (name == null || name.isBlank()) {
            int n = 1;
            for (Waypoint w : LIST) if (w.server.equals(server) && w.dim.equals(dim)) n++;
            name = "Метка " + n;
        }
        Waypoint w = new Waypoint(name.trim(), mc.player.blockPosition().getX(), mc.player.blockPosition().getY(),
                mc.player.blockPosition().getZ(), dim, server);
        LIST.add(w);
        return w;
    }
}
