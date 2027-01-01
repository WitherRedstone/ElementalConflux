package com.chinaex123.elemental_conflux.common.item;

import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.api.ReactionMode;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.entity.DendroCoreEntity;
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
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public final class ElementStaffItem extends Item {
    private static final String ELEMENT = "elemental_conflux_staff_element";
    private static final String AMOUNT = "elemental_conflux_staff_amount";
    private static final String MODE = "elemental_conflux_staff_mode";
    private static final double RANGE = 20.0;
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
        return new StaffSelection(tag.getInt(ELEMENT), tag.getInt(AMOUNT), mode);
    }

    public static void select(ItemStack stack, boolean amounts, int index) {
        if (!StaffSelection.valid(amounts, index)) return;
        CustomData.update(DataComponents.CUSTOM_DATA, stack,
                tag -> tag.putInt(amounts ? AMOUNT : ELEMENT, index));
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
                modeName(state.mode()).copy().withStyle(style -> style.withColor(modeColor(state.mode()))))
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
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(RANGE));
        Vec3 stop = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getLocation();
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
        int rgb = ElementColors.get(element);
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
        if (target instanceof DendroCoreEntity core) {
            core.reactWithElement(element, player);
        } else if (target instanceof LivingEntity living) {
            if (living instanceof Player other && (!level.getServer().isPvpAllowed() || !player.canHarmPlayer(other))) return;
            boolean applied = ElementalDamage.hurtWithElement(living, element, BASE_DAMAGE, state.attachment(), player,
                    state.mode());
            if (!applied) player.displayClientMessage(Component.translatable("staff.elemental_conflux.icd"), true);
        }
    }
}
