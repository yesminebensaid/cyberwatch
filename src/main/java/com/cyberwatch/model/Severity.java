package com.cyberwatch.model;

/**
 * Niveau de sévérité d'un incident (même échelle que Trivy : CRITICAL, HIGH, MEDIUM, LOW).
 * Le poids sert à calculer le score de risque global.
 */
public enum Severity {

    CRITICAL("Critique", "critical", 10),
    HIGH("Élevée", "high", 5),
    MEDIUM("Moyenne", "medium", 2),
    LOW("Faible", "low", 1);

    private final String label;
    private final String css;
    private final int weight;

    Severity(String label, String css, int weight) {
        this.label = label;
        this.css = css;
        this.weight = weight;
    }

    public String getLabel() {
        return label;
    }

    public String getCss() {
        return css;
    }

    public int getWeight() {
        return weight;
    }
}
