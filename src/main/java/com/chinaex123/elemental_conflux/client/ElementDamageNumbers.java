package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.api.ReactionColors;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.network.*;
import com.chinaex123.elemental_conflux.common.network.LunarStatusTextPayload.LunarStatusTextType;
import com.chinaex123.elemental_conflux.common.reaction.ElementReaction;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

import java.util.*;

@EventBusSubscriber(modid = ElementalConflux.MODID, value = Dist.CLIENT)
public final class ElementDamageNumbers {
    private static final int LIFETIME_TICKS = 24;
    private static final int STAGGER_TICKS = 3;
    private static final int WET_DISPLAY_INTERVAL_TICKS = 100;
    private static final float TEXT_SCALE = 0.035F;
    private static final int SLOT_COLUMNS = 3;
    private static final int SLOT_ROWS = 3;
    private static final int SLOT_COUNT = SLOT_COLUMNS * SLOT_ROWS;
    private static final float SLOT_COLUMN_SPACING = 0.55F;
    private static final float SLOT_ROW_SPACING = 0.36F;
    private static final float SLOT_BASE_HEIGHT = 0.32F;
    private static final float RISE_DISTANCE = 0.45F;
    private static final float FADE_START = 0.65F;

    private static final Map<Integer, List<FloatingText>> ACTIVE = new HashMap<>();
    private static final Map<Integer, Integer> LAST_WET_TICK = new HashMap<>();

    public static void addIndicator(ElementFloatingTextPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return;
        }

        Entity entity = level.getEntity(payload.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        if (payload.wet()) {
            Integer lastTick = LAST_WET_TICK.get(living.getId());
            if (lastTick != null && living.tickCount - lastTick < WET_DISPLAY_INTERVAL_TICKS) {
                return;
            }
            LAST_WET_TICK.put(living.getId(), living.tickCount);
        }

        Element element = payload.element();
        Component text = payload.wet()
                ? ElementTexts.wet() : ElementTexts.damage(payload.amount());

        List<FloatingText> texts = ACTIVE.computeIfAbsent(living.getId(), id -> new ArrayList<>());
        int startTick = nextStartTick(texts, living.tickCount);
        int slot = nextSlot(texts, startTick);
        float[] position = positionForSlot(slot);
        texts.add(new FloatingText(text, ElementColors.get(element), startTick, position[0], position[1],
                false, false, false, 0xFFFFFF, slot));
    }

    public static void addReactionIndicator(ReactionFloatingTextPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return;
        }

        Entity entity = level.getEntity(payload.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }

        ElementReaction reaction = payload.reaction();
        List<FloatingText> texts = ACTIVE.computeIfAbsent(living.getId(), id -> new ArrayList<>());
        int startTick = nextStartTick(texts, living.tickCount);
        int slot = nextSlot(texts, startTick);
        float[] position = positionForSlot(slot);
        texts.add(new FloatingText(ElementTexts.reactionName(reaction), ReactionColors.get(reaction), startTick,
                position[0], position[1], false, false, false, 0xFFFFFF, slot));
    }

    public static void addLunarIndicator(LunarFloatingTextPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(payload.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        ElementReaction reaction = payload.reaction();
        Component text = payload.reactionName()
                ? ElementTexts.reactionName(reaction) : ElementTexts.damage(payload.amount());
        int topColor = switch (reaction) {
            case LUNAR_CHARGED -> ElementColors.ELECTRO;
            case LUNAR_BLOOM -> ElementColors.DENDRO;
            case LUNAR_CRYSTALLIZE -> ElementColors.GEO;
            default -> ReactionColors.get(reaction);
        };
        List<FloatingText> texts = ACTIVE.computeIfAbsent(living.getId(), id -> new ArrayList<>());
        int startTick = nextStartTick(texts, living.tickCount);
        int slot = nextSlot(texts, startTick);
        float[] position = positionForSlot(slot);
        texts.add(new FloatingText(text, topColor, startTick, position[0], position[1], false, false, true, 0xFFFFFF, slot));
    }

    public static void addStellarIndicator(StellarFloatingTextPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(payload.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        ElementReaction reaction = payload.reaction();
        Component text = payload.reactionName()
                ? ElementTexts.reactionName(reaction) : ElementTexts.damage(payload.amount());
        List<FloatingText> texts = ACTIVE.computeIfAbsent(living.getId(), id -> new ArrayList<>());
        int startTick = nextStartTick(texts, living.tickCount);
        int slot = nextSlot(texts, startTick);
        float[] position = positionForSlot(slot);
        texts.add(new FloatingText(text, payload.topColor(), startTick, position[0], position[1], false, false, true,
                payload.bottomColor(), slot));
    }

    public static void addLunarStatusIndicator(LunarStatusTextPayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            return;
        }
        Entity entity = level.getEntity(payload.entityId());
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        LunarStatusTextType type = payload.status();
        Component text = switch (type) {
            case DEW_START -> Component.translatable("message.elemental_conflux.dew_start");
            case DEW_GAIN -> Component.translatable("message.elemental_conflux.dew_gain");
            case RESONANCE -> Component.translatable("message.elemental_conflux.resonance");
        };
        int color = type == LunarStatusTextType.RESONANCE ? ElementColors.GEO : ElementColors.DENDRO;
        List<FloatingText> texts = ACTIVE.computeIfAbsent(living.getId(), id -> new ArrayList<>());
        int startTick = nextStartTick(texts, living.tickCount);
        int slot = nextSlot(texts, startTick);
        float[] position = positionForSlot(slot);
        texts.add(new FloatingText(text, color, startTick, position[0], position[1], false, false, false, 0xFFFFFF, slot));
    }

    private static int nextStartTick(List<FloatingText> texts, int now) {
        if (texts.isEmpty()) {
            return now;
        }
        return Math.max(now, texts.get(texts.size() - 1).startTick + STAGGER_TICKS);
    }

    private static int nextSlot(List<FloatingText> texts, int startTick) {
        boolean[] used = new boolean[SLOT_COUNT];
        for (FloatingText text : texts) {
            if (text.slot >= 0 && text.slot < SLOT_COUNT) {
                used[text.slot] = true;
            }
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!used[i]) {
                return i;
            }
        }
        return Math.floorMod(startTick / STAGGER_TICKS, SLOT_COUNT);
    }

    private static float[] positionForSlot(int slot) {
        int column = slot % SLOT_COLUMNS;
        int row = slot / SLOT_COLUMNS;
        float offsetX = (column - 1) * SLOT_COLUMN_SPACING;
        float baseHeight = SLOT_BASE_HEIGHT + row * SLOT_ROW_SPACING;
        return new float[] {offsetX, baseHeight};
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            ACTIVE.clear();
            LAST_WET_TICK.clear();
            return;
        }
        LAST_WET_TICK.keySet().removeIf(id -> !(level.getEntity(id) instanceof LivingEntity));

        Iterator<Map.Entry<Integer, List<FloatingText>>> iterator = ACTIVE.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, List<FloatingText>> entry = iterator.next();
            Entity entity = level.getEntity(entry.getKey());
            if (!(entity instanceof LivingEntity living)) {
                iterator.remove();
                continue;
            }

            entry.getValue().removeIf(text -> living.tickCount - text.startTick >= LIFETIME_TICKS);
            if (entry.getValue().isEmpty()) {
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        LivingEntity entity = event.getEntity();
        List<FloatingText> texts = ACTIVE.get(entity.getId());
        if (texts == null || texts.isEmpty()) {
            return;
        }

        float partialTick = event.getPartialTick();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource bufferSource = event.getMultiBufferSource();
        Minecraft minecraft = Minecraft.getInstance();
        Font font = minecraft.font;
        EntityRenderDispatcher dispatcher = minecraft.getEntityRenderDispatcher();

        for (FloatingText text : texts) {
            float age = entity.tickCount + partialTick - text.startTick;
            if (age < 0.0F || age >= LIFETIME_TICKS) {
                continue;
            }

            float progress = age / LIFETIME_TICKS;
            float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
            float alpha = progress <= FADE_START
                    ? 1.0F
                    : Math.max(0.0F, 1.0F - (progress - FADE_START) / (1.0F - FADE_START));
            int color = ElementColors.withAlpha(text.color, alpha);

            poseStack.pushPose();
            poseStack.translate(0.0F, entity.getBbHeight() + text.baseHeight + eased * RISE_DISTANCE, 0.0F);
            poseStack.mulPose(dispatcher.cameraOrientation());
            poseStack.translate(text.offsetX, 0.0F, 0.0F);
            poseStack.scale(TEXT_SCALE, -TEXT_SCALE, TEXT_SCALE);

            float x = -font.width(text.text) / 2.0F;
            if (text.dualColor) {
                drawGradientText(font, text.text, x, color, ElementColors.withAlpha(text.bottomColor, alpha),
                        poseStack.last().pose(), bufferSource);
            } else {
                font.drawInBatch(text.text, x, 0.0F, color, false, poseStack.last().pose(), bufferSource,
                        Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            }
            poseStack.popPose();
        }

        texts.removeIf(text -> entity.tickCount + partialTick - text.startTick >= LIFETIME_TICKS);
        if (texts.isEmpty()) {
            ACTIVE.remove(entity.getId());
        }
    }

    private static void drawGradientText(Font font, Component text, float x, int topColor, int bottomColor,
            org.joml.Matrix4f matrix, MultiBufferSource bufferSource) {
        final int steps = 3;
        final float totalShift = 1.2F;
        int tr = (topColor >> 16) & 0xFF;
        int tg = (topColor >> 8) & 0xFF;
        int tb = topColor & 0xFF;
        int ta = (topColor >>> 24) & 0xFF;
        int br = (bottomColor >> 16) & 0xFF;
        int bg = (bottomColor >> 8) & 0xFF;
        int bb = bottomColor & 0xFF;
        int ba = (bottomColor >>> 24) & 0xFF;
        for (int i = 0; i < steps; i++) {
            float t = i / (float) (steps - 1);
            int r = Math.round(tr + (br - tr) * t);
            int g = Math.round(tg + (bg - tg) * t);
            int b = Math.round(tb + (bb - tb) * t);
            int a = Math.round(ta + (ba - ta) * t);
            int color = (a << 24) | (r << 16) | (g << 8) | b;
            font.drawInBatch(text, x, totalShift * t, color, false, matrix, bufferSource,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        }
    }

    private record FloatingText(Component text, int color, int startTick, float offsetX, float baseHeight,
            boolean alternateSide, boolean leftSide, boolean dualColor, int bottomColor, int slot) {
    }
}
