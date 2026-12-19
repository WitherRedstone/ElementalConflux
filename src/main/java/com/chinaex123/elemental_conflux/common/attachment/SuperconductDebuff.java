package com.chinaex123.elemental_conflux.common.attachment;

public final class SuperconductDebuff {
    public static final int DURATION_TICKS = 240;
    public static final double PHYSICAL_RES_REDUCTION = -0.4D;

    private int remainingTicks;

    public int getRemainingTicks() {
        return remainingTicks;
    }

    public void setRemainingTicks(int remainingTicks) {
        this.remainingTicks = Math.max(0, remainingTicks);
    }
}
