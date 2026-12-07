package io.github.tihiforever;

public enum tileTypes {
    NONE,
    RESIDENTIAL,
    COMMERCIAL,
    INDUSTRIAL,
    DIRT_ROAD(1000, 600),
    MOTORWAY(1800, 1600),
    ROAD(1400, 1000);

    final int maxSpeed;
    final int speedLimit;

    tileTypes() {
        this(0, 0);
    }

    tileTypes(int maxSpeed, int speedLimit) {
        this.maxSpeed = maxSpeed;
        this.speedLimit = speedLimit;
    }
}
