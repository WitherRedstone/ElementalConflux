package com.chinaex123.elemental_conflux.common.reaction;

import com.chinaex123.elemental_conflux.api.ElementShields;
import com.chinaex123.elemental_conflux.api.ElementalStats;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.entity.CrystallizeCrystalEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

final class CrystallizeReaction {

    private static final int CRYSTAL_COUNT = 1;

    static void trigger(ReactionContext context) {
        LivingEntity target = context.target();
        if (!(target.level() instanceof ServerLevel level)) {
            return;
        }

        Element crystalElement = crystalElement(context);
        double baseAngle = target.getRandom().nextDouble() * Math.PI * 2.0D;
        for (int i = 0; i < CRYSTAL_COUNT; i++) {
            double angle = baseAngle + i * (Math.PI * 2.0D / CRYSTAL_COUNT);
            double radius = 1.15D + i * 0.14D;
            double x = target.getX() + Math.cos(angle) * radius;
            double z = target.getZ() + Math.sin(angle) * radius;
            double y = ReactionSpawnUtil.findGroundY(level, x, target.getY(), z);
            CrystallizeCrystalEntity crystal = new CrystallizeCrystalEntity(level, crystalElement, x, y + 0.02D, z);
            crystal.setShieldAmount(DamageFormula.crystallizeShield(ElementShields.DEFAULT_AMOUNT,
                    ElementalStats.getElementalMastery(context.source())));
            level.addFreshEntity(crystal);
        }
    }

    private static Element crystalElement(ReactionContext context) {
        Element existing = context.existingElement();
        Element incoming = context.incomingElement();
        if (existing != null && existing != Elements.geo()) {
            return existing;
        }
        if (incoming != null && incoming != Elements.geo()) {
            return incoming;
        }
        return existing != null ? existing : incoming;
    }
}
