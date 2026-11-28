package com.sendacafe.model;

public enum PreparationArea {
    BARRA("Barra"),
    COCINA("Cocina");

    private final String label;
    PreparationArea(String label) { this.label = label; }
    public String getLabel() { return label; }
}
