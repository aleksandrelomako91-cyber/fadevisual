package com.nova.client.module;

public enum Category {
    VISUAL("Визуал"), HUD("HUD"), PERFORMANCE("FPS"), BUILD("Стройка"), AUTO("Авто");

    public final String title;
    Category(String title) { this.title = title; }
}
