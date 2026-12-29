package com.nova.client.waypoint;

public class Waypoint {
    public String name;
    public int x, y, z;
    public String dim, server;
    public boolean visible = true;

    public Waypoint(String name, int x, int y, int z, String dim, String server) {
        this.name = name; this.x = x; this.y = y; this.z = z; this.dim = dim; this.server = server;
    }
}
