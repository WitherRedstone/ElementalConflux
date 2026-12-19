package com.chinaex123.elemental_conflux.common.reaction;

import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public final class StellarEnvironment {
    @Nullable
    private static Boolean forced;

    private StellarEnvironment() {
    }

    public static boolean isStellarEnvironment(Level level) {
        if (forced != null) {
            return forced;
        }
        return level.dimension() == Level.END;
    }

    public static void setForced(@Nullable Boolean value) {
        forced = value;
    }
}