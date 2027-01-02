package com.chinaex123.elemental_conflux.client;

import com.chinaex123.elemental_conflux.ElementalConflux;
import com.chinaex123.elemental_conflux.api.ElementColors;
import com.chinaex123.elemental_conflux.api.ElementTexts;
import com.chinaex123.elemental_conflux.api.Elements;
import com.chinaex123.elemental_conflux.client.element.Element;
import com.chinaex123.elemental_conflux.common.item.ElementStaffItem;
import com.chinaex123.elemental_conflux.common.item.StaffSelection;
import com.chinaex123.elemental_conflux.common.network.StaffAreaPayload;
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
    enum WheelType {
        ELEMENT("element"), AMOUNT("amount"), AREA("area");

        private final String titleKey;

        WheelType(String titleKey) {
            this.titleKey = "staff.elemental_conflux." + titleKey;
        }
    }

    private final InteractionHand hand;
    private final int slot;
    private final WheelType type;
    private final StaffSelection current;
    private final List<Element> elements = Elements.all();
    private final ResourceLocation plate;
    private final ResourceLocation[] highlights;
    private int hover = -1;
    private boolean finished;
    private boolean areaConfirmReady;
    private boolean areaScrolled;

    StaffWheelScreen(InteractionHand hand, boolean amounts, Player player) {
        this(hand, amounts ? WheelType.AMOUNT : WheelType.ELEMENT, player);
    }

    StaffWheelScreen(InteractionHand hand, WheelType type, Player player) {
        super(Component.translatable(type.titleKey));
        this.hand = hand;
        this.slot = player.getInventory().selected;
        this.type = type;
        current = ElementStaffItem.read(player.getItemInHand(hand));
        highlights = new ResourceLocation[type == WheelType.AREA ? StaffSelection.AREA_COUNT
                : StaffSelection.count(type == WheelType.AMOUNT)];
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
        double dx = x - width / 2, dy = y - height / 2;
        double deadZone = radius() * 0.32;
        hover = dx * dx + dy * dy <= deadZone * deadZone ? -1
                : Math.floorMod((int) Math.floor(Math.atan2(dx, -dy) * highlights.length / (2 * Math.PI) + 0.5),
                        highlights.length);
    }

    private int currentIndex() {
        return switch (type) {
            case ELEMENT -> current.elementIndex();
            case AMOUNT -> current.amountIndex();
            case AREA -> current.areaIndex();
        };
    }

    private void finish() {
        if (finished || minecraft.screen != this) return;
        finished = true;
        int selected = hover >= 0 ? hover : type == WheelType.AREA ? currentIndex() : -1;
        if (selected >= 0 && stillHolding() && minecraft.isWindowActive()) {
            if (type == WheelType.AREA) {
                PacketDistributor.sendToServer(new StaffAreaPayload(hand == InteractionHand.OFF_HAND, slot, selected));
            } else {
                PacketDistributor.sendToServer(new StaffChoicePayload(hand == InteractionHand.OFF_HAND, slot,
                        type == WheelType.AMOUNT, selected));
            }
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
        if (type == WheelType.ELEMENT && key.getType() == InputConstants.Type.KEYSYM && key.getValue() >= 0
                && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key.getValue())) finish();
        var areaKey = StaffControls.AREA_WHEEL.getKey();
        if (type == WheelType.AREA && areaKey.getType() == InputConstants.Type.KEYSYM && areaKey.getValue() >= 0
                && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(), areaKey.getValue())) {
            areaConfirmReady = true;
        }
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (type == WheelType.AREA && StaffControls.AREA_WHEEL.matches(keyCode, scanCode)) {
            areaConfirmReady = true;
            return true;
        }
        if (type == WheelType.ELEMENT && StaffControls.WHEEL.matches(keyCode, scanCode)) {
            finish();
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void mouseMoved(double x, double y) {
        areaScrolled = false;
        point(x, y);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (!areaScrolled) point(x, y);
        if (type != WheelType.ELEMENT
                && (button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)) finish();
        else if (type == WheelType.AREA && StaffControls.AREA_WHEEL.matchesMouse(button) && areaConfirmReady) finish();
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (!areaScrolled) point(x, y);
        if (type == WheelType.AREA && StaffControls.AREA_WHEEL.matchesMouse(button)) areaConfirmReady = true;
        if (type == WheelType.AMOUNT && minecraft.options.keyUse.matchesMouse(button) && hover >= 0) finish();
        else if (type == WheelType.ELEMENT && StaffControls.WHEEL.matchesMouse(button)) finish();
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (vertical != 0) {
            int i = hover >= 0 ? hover : currentIndex();
            hover = Math.floorMod(i + (vertical > 0 ? -1 : 1), highlights.length);
            areaScrolled = type == WheelType.AREA;
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (type == WheelType.AREA && StaffControls.AREA_WHEEL.matches(key, scan)) {
            if (areaConfirmReady) finish();
            return true;
        }
        if (type != WheelType.ELEMENT && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            finish();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int cx = width / 2, cy = height / 2, r = radius();
        int active = hover >= 0 ? hover : currentIndex();
        StaffSelection preview = type == WheelType.AREA ? current.chooseArea(active)
                : current.choose(type == WheelType.AMOUNT, active);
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
            if (type == WheelType.AREA) {
                g.drawCenteredString(font, ElementStaffItem.areaName(i), x, y - 4,
                        active == i ? 0xFFFFDF98 : 0xFFF0F5FC);
            } else if (type == WheelType.AMOUNT) {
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
        g.drawCenteredString(font, type == WheelType.AREA ? ElementStaffItem.areaName(preview.areaIndex())
                : Component.literal(ElementStaffItem.units(preview)), cx, cy + 13, 0xFFFFE8AA);
        g.drawCenteredString(font, ElementStaffItem.modeName(preview.mode()), cx, Math.max(4, cy - r - 24),
                0xFF000000 | ElementStaffItem.modeColor(preview.mode()));
        g.drawCenteredString(font, title, cx, cy - r - 12, 0xFFFFE4A8);
        String hintKey = switch (type) {
            case ELEMENT -> "staff.elemental_conflux.pick_element";
            case AMOUNT -> "staff.elemental_conflux.pick_amount";
            case AREA -> "staff.elemental_conflux.pick_area";
        };
        g.drawCenteredString(font, Component.translatable(hintKey), cx, cy + r + 3, 0xFFE2EBFB);
    }

    private static void blit(GuiGraphics g, ResourceLocation texture, int x, int y, int size, int source) {
        g.blit(texture, x - size / 2, y - size / 2, size, size, 0F, 0F, source, source, source, source);
    }
}
