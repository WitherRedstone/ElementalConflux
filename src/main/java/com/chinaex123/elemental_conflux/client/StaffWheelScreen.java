package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import com.chinaex123.elemental_conflux.common.item.StaffSelection;
import com.chinaex123.elemental_conflux.common.network.StaffChoicePayload;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.List;

final class StaffWheelScreen extends Screen {
    private final InteractionHand hand;
    private final int slot;
    private final boolean amounts;
    private final StaffSelection current;
    private final List<Element> elements = Elements.all();
    private final ResourceLocation plate;
    private final ResourceLocation[] highlights;
    private int hover = -1;
    private boolean finished;

    StaffWheelScreen(InteractionHand hand, boolean amounts, Player player) {
        super(Component.translatable(amounts ? "staff.elemental_conflux.amount" : "staff.elemental_conflux.element"));
        this.hand = hand;
        this.slot = player.getInventory().selected;
        this.amounts = amounts;
        current = ElementStaffItem.read(player.getItemInHand(hand));
        highlights = new ResourceLocation[StaffSelection.count(amounts)];
        String root = "textures/gui/staff/" + highlights.length;
        plate = ElementalConflux.id(root + ".png");
        for (int i = 0; i < highlights.length; i++) highlights[i] = ElementalConflux.id(root + "_" + i + ".png");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private boolean stillHolding() {
        Player p = minecraft.player;
        return p != null && p.isAlive() && !p.isSpectator()
                && (hand == InteractionHand.OFF_HAND || p.getInventory().selected == slot)
                && p.getItemInHand(hand).getItem() instanceof ElementStaffItem;
    }

    private int radius() {
        return Math.clamp(width / 2 - 6, 38, Math.clamp(height / 2 - 32, 38, 110));
    }

    private void point(double x, double y) {
        hover = StaffSelection.sector(amounts, x - width / 2, y - height / 2, radius() * 0.32);
    }

    private void finish() {
        if (finished || minecraft.screen != this) return;
        finished = true;
        if (hover >= 0 && stillHolding() && minecraft.isWindowActive()) {
            PacketDistributor.sendToServer(new StaffChoicePayload(hand == InteractionHand.OFF_HAND, slot, amounts, hover));
        }
        onClose();
    }

    @Override
    public void tick() {
        if (!stillHolding() || !minecraft.isWindowActive()) {
            onClose();
            return;
        }
        var key = StaffControls.WHEEL.getKey();
        if (!amounts && key.getType() == InputConstants.Type.KEYSYM && key.getValue() >= 0
                && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key.getValue())) finish();
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (!amounts && StaffControls.WHEEL.matches(keyCode, scanCode)) {
            finish();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void mouseMoved(double x, double y) {
        point(x, y);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        point(x, y);
        if (amounts && (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)) finish();
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        point(x, y);
        if (amounts && minecraft.options.keyUse.matchesMouse(button) && hover >= 0) finish();
        else if (!amounts && StaffControls.WHEEL.matchesMouse(button)) finish();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (vertical != 0) {
            int i = hover >= 0 ? hover : amounts ? current.amountIndex() : current.elementIndex();
            hover = Math.floorMod(i + (vertical > 0 ? -1 : 1), highlights.length);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (amounts && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            finish();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cx = width / 2, cy = height / 2, r = radius();
        int active = hover >= 0 ? hover : amounts ? current.amountIndex() : current.elementIndex();
        StaffSelection preview = current.choose(amounts, active);
        Element element = elements.get(preview.elementIndex());
        int color = 0xFF000000 | ElementColors.get(element);
        g.fill(0, 0, width, height, 0x43040B17);
        blit(g, plate, cx, cy, 2 * r, 512);
        blit(g, highlights[active], cx, cy, 2 * r, 512);
        int size = Math.max(12, r / 4);
        for (int i = 0; i < highlights.length; i++) {
            double angle = 2 * Math.PI * i / highlights.length;
            int x = cx + (int) Math.round(Math.sin(angle) * r * 0.705);
            int y = cy - (int) Math.round(Math.cos(angle) * r * 0.705);
            if (amounts) {
                var value = current.choose(true, i);
                g.drawCenteredString(font, ElementStaffItem.units(value), x, y - 10, active == i ? 0xFFFFDF98 : 0xFFF0F5FC);
                g.drawCenteredString(font, Component.translatable("staff.elemental_conflux.level." + i),
                        x, y + 2, active == i ? 0xFFFFEDBF : 0xFFB4C7D7);
            } else {
                blit(g, elements.get(i).icon(), x, y, size + (active == i ? 4 : 0), 128);
            }
        }
        blit(g, element.icon(), cx, cy - r / 7, size, 128);
        g.drawCenteredString(font, ElementTexts.elementName(element), cx, cy + 2, color);
        g.drawCenteredString(font, ElementStaffItem.units(preview), cx, cy + 13, 0xFFFFE8AA);
        g.drawCenteredString(font, ElementStaffItem.modeName(preview.mode()), cx, Math.max(4, cy - r - 24),
                0xFF000000 | ElementStaffItem.modeColor(preview.mode()));
        g.drawCenteredString(font, title, cx, cy - r - 12, 0xFFFFE4A8);
        g.drawCenteredString(font, Component.translatable(amounts ? "staff.elemental_conflux.pick_amount"
                : "staff.elemental_conflux.pick_element"), cx, cy + r + 3, 0xFFE2EBFB);
    }

    private static void blit(GuiGraphics g, ResourceLocation texture, int x, int y, int size, int source) {
        g.blit(texture, x - size / 2, y - size / 2, size, size, 0F, 0F, source, source, source, source);
    }
}
