package com.chinaex123.elemental_conflux.common.item;

import com.chinaex123.elemental_conflux.api.*;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.attachment.LunarBloomDew;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreEntity;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreExplosionEntity;
import com.chinaex123.elemental_conflux.common.init.ModAttachments;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.chinaex123.elemental_conflux.common.reaction.LunarDamage;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ElementStaffItem extends Item {
    private static final String ELEMENT = "elemental_conflux_staff_element";
    private static final String AMOUNT = "elemental_conflux_staff_amount";
    private static final String MODE = "elemental_conflux_staff_mode";
    private static final String AREA = "elemental_conflux_staff_area";
    private static final double RANGE = 20.0;
    private static final double AREA_HALF_HEIGHT = 1.5;
    private static final float BASE_DAMAGE = 1.0F;

    public ElementStaffItem(Properties properties) {
        super(properties);
    }

    public static StaffSelection read(ItemStack stack) {
        var tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        ReactionMode mode = switch (tag.getString(MODE)) {
            case "lunar" -> ReactionMode.LUNAR;
            case "stellar" -> ReactionMode.STELLAR;
            default -> ReactionMode.NORMAL;
        };
        return new StaffSelection(tag.getInt(ELEMENT), tag.getInt(AMOUNT), mode, tag.getInt(AREA));
    }

    public static void select(ItemStack stack, boolean amounts, int index) {
        if (!StaffSelection.valid(amounts, index)) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putInt(amounts ? AMOUNT : ELEMENT, index));
    }

    public static void selectArea(ItemStack stack, int index) {
        if (!StaffSelection.validArea(index)) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(AREA, index));
    }

    public static Component areaName(int index) {
        return Component.translatable("staff.elemental_conflux.area." + (StaffSelection.validArea(index) ? index : 0));
    }

    public static void cycleMode(ItemStack stack) {
        String mode = switch (read(stack).nextMode()) {
            case NORMAL -> "normal";
            case LUNAR -> "lunar";
            case STELLAR -> "stellar";
        };
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(MODE, mode));
    }

    public static Component modeName(ReactionMode mode) {
        return Component.translatable(switch (mode) {
            case NORMAL -> "staff.elemental_conflux.mode.normal";
            case LUNAR -> "staff.elemental_conflux.mode.lunar";
            case STELLAR -> "staff.elemental_conflux.mode.stellar";
        });
    }

    public static int modeColor(ReactionMode mode) {
        return switch (mode) {
            case NORMAL -> 0xD7E5F2;
            case LUNAR -> 0xFFD88A;
            case STELLAR -> 0xC4AEFF;
        };
    }

    public static String units(StaffSelection state) {
        return ElementTexts.formatAmount((float) state.attachment().getAmountUnits()) + "U";
    }

    public static Component summary(StaffSelection state) {
        Element element = Elements.all().get(state.elementIndex());
        return Component.translatable("staff.elemental_conflux.selection",
                        ElementTexts.elementName(element), units(state),
                        modeName(state.mode()).copy().withStyle(style -> style.withColor(modeColor(state.mode()))),
                        areaName(state.areaIndex()))
                .withStyle(style -> style.withColor(ElementColors.get(element)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(summary(read(stack)));
        lines.add(Component.translatable("staff.elemental_conflux.controls",
                Component.keybind("key.use"), Component.keybind("key.elemental_conflux.wheel"),
                Component.keybind("key.sneak")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("staff.elemental_conflux.mode_controls",
                Component.keybind("key.elemental_conflux.reaction_mode")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("staff.elemental_conflux.area_controls",
                Component.keybind("key.elemental_conflux.area_wheel")).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("staff.elemental_conflux.resource_controls",
                Component.keybind("key.elemental_conflux.consume_resource")).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, lines, flag);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || player.isSpectator()) return InteractionResultHolder.pass(stack);
        if (level instanceof ServerLevel server && !player.getCooldowns().isOnCooldown(this)) {
            cast(server, player, read(stack));
            player.getCooldowns().addCooldown(this, 4);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    private static void cast(ServerLevel level, Player player, StaffSelection state) {
        Element element = Elements.all().get(state.elementIndex());
        LunarBloomDew dew = player.getExistingDataOrNull(ModAttachments.LUNAR_BLOOM_DEW);
        boolean bloomPrepared = dew != null && dew.isBloomPrepared();
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(RANGE));
        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player));
        Vec3 stop = blockHit.getLocation();
        Entity target = null;
        AABB search = new AABB(start, stop).inflate(0.2);
        for (Entity candidate : level.getEntities(player, search, entity -> entity.isAlive()
                && !entity.isSpectator() && entity.isPickable()
                && (entity instanceof LivingEntity || entity instanceof DendroCoreEntity))) {
            AABB box = candidate.getBoundingBox().inflate(0.08);
            Vec3 point = box.contains(start) ? start : box.clip(start, stop).orElse(null);
            if (point == null) continue;
            stop = point;
            target = candidate;
        }
        int rgb = bloomPrepared && !(target instanceof DendroCoreEntity)
                ? ElementColors.DENDRO : ElementColors.get(element);
        Vector3f color = new Vector3f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
        DustParticleOptions dust = new DustParticleOptions(color, 0.85F);
        Vec3 tip = start.add(player.getLookAngle().scale(0.5)).add(0, -0.22, 0);
        Vec3 delta = stop.subtract(tip);
        int samples = Math.min(32, 2 + (int) (delta.length() * 2));
        for (int i = 1; i < samples; i++) {
            Vec3 p = tip.add(delta.scale((double) i / samples));
            level.sendParticles(dust, p.x, p.y, p.z, 1, 0.012, 0.012, 0.012, 0.0);
        }
        level.sendParticles(dust, stop.x, stop.y, stop.z, 9, 0.1, 0.1, 0.1, 0.02);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundSource.PLAYERS, 0.55F, 1.35F);
        List<Entity> targets;
        if (state.areaSize() == 0) {
            targets = target == null ? List.of() : List.of(target);
        } else {
            if (target == null && blockHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) return;
            double halfSize = state.areaSize() / 2.0;
            AABB area = new AABB(stop, stop).inflate(halfSize, AREA_HALF_HEIGHT, halfSize);
            targets = new ArrayList<>(level.getEntities(player, area, entity -> entity.isAlive()
                    && !entity.isSpectator() && entity.isPickable()
                    && (entity instanceof LivingEntity || entity instanceof DendroCoreEntity)));
            if (target != null && !targets.contains(target)) targets.add(target);
            targets.sort(Comparator.comparingDouble((Entity entity) -> player.distanceToSqr(entity))
                    .thenComparingInt(Entity::getId));
            showArea(level, stop, halfSize, dust);
        }
        boolean bloomHit = false;
        boolean applicationBlocked = false;
        for (Entity victim : targets) {
            if (!victim.isAlive() || victim.isRemoved()) continue;
            if (victim instanceof Player other && (!level.getServer().isPvpAllowed() || !player.canHarmPlayer(other)))
                continue;
            if (state.areaSize() > 0 && victim != target && !player.hasLineOfSight(victim)) continue;
            if (victim instanceof DendroCoreEntity core) {
                core.reactWithElement(element, player);
            } else if (victim instanceof LivingEntity living) {
                if (bloomPrepared) {
                    float damage = LunarDamage.bloomDamage(living, player, BASE_DAMAGE);
                    if (ElementalDamage.tryHurtLunar(living, ElementReaction.LUNAR_BLOOM, damage, player)) {
                        bloomHit = true;
                        DendroCoreExplosionEntity.flash(living, ElementReaction.LUNAR_BLOOM, ElementColors.DENDRO);
                        ElementDisplay.showLunarReaction(living, ElementReaction.LUNAR_BLOOM);
                        ElementalDamage.showLunarDamage(living, ElementReaction.LUNAR_BLOOM, damage);
                    }
                } else {
                    boolean applied = ElementalDamage.hurtWithElement(living, element, BASE_DAMAGE, state.attachment(), player,
                            state.mode());
                    applicationBlocked |= !applied;
                }
            }
        }
        if (bloomHit) LunarBloomDew.consumePreparedBloom(player);
        if (applicationBlocked)
            player.displayClientMessage(Component.translatable("staff.elemental_conflux.icd"), true);
    }

    private static void showArea(ServerLevel level, Vec3 center, double halfSize, DustParticleOptions dust) {
        int segments = (int) (halfSize * 4);
        for (int i = 0; i < segments; i++) {
            double offset = -halfSize + halfSize * 2 * i / segments;
            level.sendParticles(dust, center.x + offset, center.y + 0.03, center.z - halfSize, 1, 0, 0, 0, 0);
            level.sendParticles(dust, center.x + halfSize, center.y + 0.03, center.z + offset, 1, 0, 0, 0, 0);
            level.sendParticles(dust, center.x - offset, center.y + 0.03, center.z + halfSize, 1, 0, 0, 0, 0);
            level.sendParticles(dust, center.x - halfSize, center.y + 0.03, center.z - offset, 1, 0, 0, 0, 0);
        }
    }
}
