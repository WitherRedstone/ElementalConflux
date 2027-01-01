package com.chinaex123.elemental_conflux.common.reaction;

public final class DamageFormula {
    public static final float REACTION_BASE = 2.0F;


    public static double masteryFactor(double mastery, double coefficient, double offset) {
        double em = Math.max(0.0D, mastery);
        return 1.0D + coefficient * em / (em + offset);
    }

    public static double resistanceMultiplier(double resistance) {
        if (resistance < 0.0D) return 1.0D - resistance / 2.0D;
        if (resistance < 0.75D) return 1.0D - resistance;
        return 1.0D / (4.0D * resistance + 1.0D);
    }

    public static double expectedCrit(double rate, double damage) {
        return 1.0D + Math.clamp(rate, 0.0D, 1.0D) * Math.max(0.0D, damage);
    }

    public static float directDamage(double base, double additive, double amplification,
            double bonus, double crit, double resistance, double defense) {
        return (float) Math.max(0.0D, (Math.max(0.0D, base) + Math.max(0.0D, additive))
                * Math.max(0.0D, amplification) * Math.max(0.0D, 1.0D + bonus)
                * Math.max(0.0D, crit) * Math.max(0.0D, resistance) * Math.max(0.0D, defense));
    }

    public static double catalyzeBonus(double multiplier, double mastery) {
        return REACTION_BASE * multiplier * masteryFactor(mastery, 5.0D, 1200.0D);
    }

    public static double transformativeBase(double multiplier, double mastery, double reactionBonus) {
        return REACTION_BASE * multiplier
                * Math.max(0.0D, masteryFactor(mastery, 16.0D, 2000.0D) + reactionBonus);
    }

    public static float crystallizeShield(double base, double mastery) {
        return (float) (Math.max(0.0D, base) * masteryFactor(mastery, 40.0D / 9.0D, 1400.0D));
    }
}
