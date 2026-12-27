package jmom.city;

/** Pełne wyliczenie miasta na jedną turę. */
public record CityReport(int landFood, int maxPopulation, int growthCeiling, int rebels, int subsistenceFarmers, int farmers, int workers,
                         int food, int foodSurplus, int production, int productionBonus, int taxes, int mineralGold,
                         int goldBonus, int tradeGoods, int upkeep, int power, int research, int growth) {

    public int goldIncome() {
        return (taxes + mineralGold) * (100 + goldBonus) / 100 + tradeGoods;
    }

    public int netGold() {
        return goldIncome() - upkeep;
    }

    public boolean starving() {
        return foodSurplus < 0;
    }
}
