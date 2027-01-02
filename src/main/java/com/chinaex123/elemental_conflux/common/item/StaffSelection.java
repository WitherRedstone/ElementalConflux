package com.chinaex123.elemental_conflux.common.item;

import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.api.ReactionMode;

public record StaffSelection(int elementIndex, int amountIndex, ReactionMode mode, int areaIndex) {
    public static final int ELEMENT_COUNT = 7;
    public static final int AREA_COUNT = 4;
    private static final ElementAttachment[] AMOUNTS = {
            ElementAttachment.WEAK, ElementAttachment.MEDIUM,
            ElementAttachment.STRONG, ElementAttachment.VERY_STRONG
    };

    public StaffSelection {
        if (!valid(false, elementIndex)) elementIndex = 0;
        if (!valid(true, amountIndex)) amountIndex = 0;
        if (mode == null) mode = ReactionMode.NORMAL;
        if (!validArea(areaIndex)) areaIndex = 0;
    }

    public StaffSelection(int elementIndex, int amountIndex, ReactionMode mode) {
        this(elementIndex, amountIndex, mode, 0);
    }

    public StaffSelection(int elementIndex, int amountIndex) {
        this(elementIndex, amountIndex, ReactionMode.NORMAL);
    }

    public static int count(boolean amounts) {
        return amounts ? AMOUNTS.length : ELEMENT_COUNT;
    }

    public static boolean valid(boolean amounts, int index) {
        return index >= 0 && index < count(amounts);
    }

    public static boolean validArea(int index) {
        return index >= 0 && index < AREA_COUNT;
    }

    public int areaSize() {
        return areaIndex == 0 ? 0 : areaIndex * 2 + 1;
    }

    public StaffSelection choose(boolean amounts, int index) {
        if (!valid(amounts, index)) return this;
        return amounts ? new StaffSelection(elementIndex, index, mode, areaIndex)
                : new StaffSelection(index, amountIndex, mode, areaIndex);
    }

    public StaffSelection chooseArea(int index) {
        return validArea(index) ? new StaffSelection(elementIndex, amountIndex, mode, index) : this;
    }

    public ReactionMode nextMode() {
        return switch (mode) {
            case NORMAL -> ReactionMode.LUNAR;
            case LUNAR -> ReactionMode.STELLAR;
            case STELLAR -> ReactionMode.NORMAL;
        };
    }

    public ElementAttachment attachment() {
        return AMOUNTS[amountIndex];
    }

    public static int sector(boolean amounts, double dx, double dy, double deadZone) {
        if (dx * dx + dy * dy <= deadZone * deadZone) return -1;
        int count = count(amounts);
        return Math.floorMod((int) Math.floor(Math.atan2(dx, -dy) * count / (2 * Math.PI) + 0.5), count);
    }
}
