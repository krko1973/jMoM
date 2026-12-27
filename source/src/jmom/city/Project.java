package jmom.city;

/** Na co idzie produkcja miasta. building jest wypełnione tylko dla rodzaju BUILDING. */
public record Project(Kind kind, String building) {
    public enum Kind { BUILDING, SETTLERS, TRADE_GOODS, HOUSING }

    public static final Project TRADE_GOODS = new Project(Kind.TRADE_GOODS, null);
    public static final Project HOUSING = new Project(Kind.HOUSING, null);
    public static final Project SETTLERS = new Project(Kind.SETTLERS, null);

    public static Project of(String building) {
        return new Project(Kind.BUILDING, building);
    }

    public boolean hasCost() {
        return kind == Kind.BUILDING || kind == Kind.SETTLERS;
    }

    @Override
    public String toString() {
        return switch (kind) {
            case BUILDING -> building;
            case SETTLERS -> "Settlers";
            case TRADE_GOODS -> "Trade Goods";
            case HOUSING -> "Housing";
        };
    }
}
