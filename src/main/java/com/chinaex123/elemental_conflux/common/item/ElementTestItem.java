package com.chinaex123.elemental_conflux.common.item;

import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.api.ElementalDamage;
import com.chinaex123.elemental_conflux.client.element.Element;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

public final class ElementTestItem extends Item {
    public static final float TEST_DAMAGE = 1.0F;

    private final Supplier<Element> element;

    public ElementTestItem(Properties properties, Supplier<Element> element) {
        super(properties);
        this.element = element;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand usedHand) {
        if (player.level().isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        Element current = element.get();
        boolean applied = ElementalDamage.hurtWithElement(target, current, TEST_DAMAGE, ElementAttachment.WEAK, player);
        player.displayClientMessage(
                Component.translatable(
                        applied ? "message.elemental_conflux.test_item.applied" : "message.elemental_conflux.test_item.cooldown",
                        ElementTexts.elementName(current), ElementTexts.formatAmount(TEST_DAMAGE)),
                true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        Element current = element.get();
        tooltipComponents.add(Component.translatable("item.elemental_conflux.element_test_item.tooltip").withStyle(ChatFormatting.GRAY));
        tooltipComponents.add(ElementTexts.elementName(current).copy().withStyle(style -> style.withColor(ElementColors.get(current))));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
