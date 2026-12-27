package jmom.config;

/** Zasady walki z walka.ini. Szanse w procentach, zawsze wielokrotności 10. */
public record CombatRules(int hit, int block, int minimum, int rangePenalty, int rangeStep, int longRangeMax, int largeShield, int immunity,
                          int weaponImmunity, int immolation, int fireball, int doomBolt, int healing, int distance, boolean attackerFirst, boolean defenderStrikes,
                          int turnLimit) {}
