package com.chinaex123.elemental_conflux.common.reaction;

import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

public final class LunarEnvironment {
    @Nullable
    private static Boolean forced;

    private LunarEnvironment() {
    }

    public static boolean isLunarEnvironment(Level level) {
        if (forced != null) {
            return forced;
        }
        return level.isNight();
    }

    public static void setForced(@Nullable Boolean value) {
        forced = value;
    }
}
