package fridge;

public enum Unit {
    UNIT(UnitType.COUNT, 1.0),
    DOZEN(UnitType.COUNT, 12.0),
    MG(UnitType.MASS, 0.001),
    G(UnitType.MASS, 1.0),
    KG(UnitType.MASS, 1000.0),
    ML(UnitType.VOLUME, 1.0),
    L(UnitType.VOLUME, 1000.0);


    private final UnitType type;
    private final double toBase;

    public UnitType getType() {
        return type;
    }

    public double getToBase() {
        return toBase;
    }

    public enum UnitType {
        VOLUME,
        MASS,
        COUNT
    }

    Unit(UnitType type, double toBase) {
        this.type = type;
        this.toBase = toBase;
    }
}

/*
 *     UNIT,
 *     ML,
 *     L,
 *     G,
 *     KG,
 *     MG,
 *     TEASPOON,
 *     TABLESPOON
 */

// 1 tablespoon approx 15 g
// 1 teaspoon approx 5 g