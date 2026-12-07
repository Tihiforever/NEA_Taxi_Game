package io.github.tihiforever;

public enum tileTypes {
    NONE,
    RESIDENTIAL,
    COMMERCIAL,
    INDUSTRIAL,
    DIRT_ROAD(1000, 600, 6),
    MOTORWAY(1800, 1600, 1),
    ROAD(1400, 1000, 3);

    final int maxSpeed;
    final int speedLimit;
    final int cost;

    tileTypes() {
        this(0, 0, 0);
    }

    tileTypes(int maxSpeed, int speedLimit, int cost) {
        this.maxSpeed = maxSpeed;
        this.speedLimit = speedLimit;
        this.cost = cost;
    }
}
