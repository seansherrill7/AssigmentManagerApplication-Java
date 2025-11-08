package com.example.manager;

public enum Priority {

    LOW(0, 0, 1.15),
    MEDIUM(16, 21, 1.00),
    HIGH(31, 61, 0.85);

    private final int minPoints;
    private final int minMins;
    private final double radiusMultiplier;

    Priority(int minPoints, int minMins, double radiusMultiplier) {
        this.minPoints = minPoints;
        this.minMins = minMins;
        this.radiusMultiplier = radiusMultiplier;
    }

    public int getMinPoints() {
        return minPoints;
    }

    public int getMinMins() {
        return minMins;
    }

    public double getRadiusMultiplier() { return radiusMultiplier; }
}
