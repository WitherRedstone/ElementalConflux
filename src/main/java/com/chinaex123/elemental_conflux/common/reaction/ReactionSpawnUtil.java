package com.chinaex123.elemental_conflux.common.reaction;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

final class ReactionSpawnUtil {

    static double findGroundY(ServerLevel level, double x, double fallbackY, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(
                (int) Math.floor(x), (int) Math.floor(fallbackY) + 1, (int) Math.floor(z));
        for (int i = 0; i < 6; i++) {
            if (!level.getBlockState(pos).isAir()) {
                return pos.getY() + 1.0D;
            }
            pos.move(0, -1, 0);
        }
        return fallbackY;
    }
}
