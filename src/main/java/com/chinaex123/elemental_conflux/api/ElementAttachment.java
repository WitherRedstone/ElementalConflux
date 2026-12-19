package com.chinaex123.elemental_conflux.api;

public enum ElementAttachment {
    /** 弱附着：1U，瞬间实际量 0.8U，最长 9.5 秒，衰减 0.0842 U/s */
    WEAK(1.0D, 0.8D, 9.5D, 0.0842D),
    /** 中附着：1.5U，瞬间实际量 1.2U，最长 10.75 秒，衰减 0.1116 U/s */
    MEDIUM(1.5D, 1.2D, 10.75D, 0.1116D),
    /** 强附着：2U，瞬间实际量 1.6U，最长 12 秒，衰减 0.1333 U/s */
    STRONG(2.0D, 1.6D, 12.0D, 0.1333D),
    /** 超强附着：4U，瞬间实际量 3.2U，最长 17 秒，衰减 0.1882 U/s */
    VERY_STRONG(4.0D, 3.2D, 17.0D, 0.1882D);

    private static final int TICKS_PER_SECOND = 20;

    private final double amountUnits;
    private final double initialGauge;
    private final double maxDurationSeconds;
    private final double decayPerSecond;
    private final double decayPerTick;

    ElementAttachment(double amountUnits, double initialGauge, double maxDurationSeconds, double decayPerSecond) {
        this.amountUnits = amountUnits;
        this.initialGauge = initialGauge;
        this.maxDurationSeconds = maxDurationSeconds;
        this.decayPerSecond = decayPerSecond;
        this.decayPerTick = decayPerSecond / TICKS_PER_SECOND;
    }

    /** 附着的基础元素量（U） */
    public double getAmountUnits() {
        return amountUnits;
    }

    /** 附着瞬间的实际元素量（U） */
    public double getInitialGauge() {
        return initialGauge;
    }

    /** 最长附着时间（秒） */
    public double getMaxDurationSeconds() {
        return maxDurationSeconds;
    }

    /** 最长附着时间（tick） */
    public int getMaxDurationTicks() {
        return (int) Math.round(maxDurationSeconds * TICKS_PER_SECOND);
    }

    /** 每秒衰减量（U/s） */
    public double getDecayPerSecond() {
        return decayPerSecond;
    }

    /** 每 tick 衰减量（U/tick） */
    public double getDecayPerTick() {
        return decayPerTick;
    }
}
