package io.github.tihiforever;

public enum Upgrades {
    SPEED1(750),
    SPEED2(1500),
    SPEED3(3000),

    HANDLING1(675),
    HANDLING2(1350),
    HANDLING3(2700),

    BRAKES1(600),
    BRAKES2(1800),

    FARES1(1125),
    FARES2(2250),
    FARES3(4500),

    PASSENGERS1(1800),
    PASSENGERS2(1800),
    PASSENGERS3(3750),

    DISPATCH1(750),
    DISPATCH2(2250),
    DISPATCH3(3000);

    public final int price;

    Upgrades(int price) {
        this.price = price;
    }
}
