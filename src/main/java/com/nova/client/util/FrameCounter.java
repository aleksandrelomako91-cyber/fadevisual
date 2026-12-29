package com.nova.client.util;

/** Counts rendered frames per second (call frame() once per rendered frame). */
public final class FrameCounter {
    public static int fps;
    private static int frames;
    private static long last = System.currentTimeMillis();

    private FrameCounter() {}

    public static void frame() {
        frames++;
        long now = System.currentTimeMillis();
        if (now - last >= 1000) {
            fps = frames;
            frames = 0;
            last = now;
        }
    }
}
