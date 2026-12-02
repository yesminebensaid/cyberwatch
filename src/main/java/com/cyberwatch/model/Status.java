package com.cyberwatch.model;

/** Cycle de vie d'un incident. */
public enum Status {

    OPEN("Ouvert"),
    IN_PROGRESS("En cours"),
    RESOLVED("Résolu");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
