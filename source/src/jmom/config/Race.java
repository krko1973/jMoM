package jmom.config;

import java.util.List;
import java.util.Map;

public record Race(String name, Plane plane, int foodPerFarmer, int productionPerWorker, int growth,
                   int outpostGrowth, int settlersCost, int settlersUpkeep, double powerPerThousand, int mineralMultiplier, int taxMultiplier, int tradeBonus,
                   List<IniFile.Weighted> startingUnits, Map<String, Integer> unrestByCapitalRace) {}
