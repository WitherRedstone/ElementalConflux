package com.chinaex123.elemental_conflux.common.item;

import com.chinaex123.elemental_conflux.api.ElementAttachment;
import com.chinaex123.elemental_conflux.api.ReactionMode;

public record StaffSelection(int elementIndex, int amountIndex, ReactionMode mode) {
    public static final int ELEMENT_COUNT = 7;
    private static final ElementAttachment[] AMOUNTS = {
            ElementAttachment.WEAK, ElementAttachment.MEDIUM,
            ElementAttachment.STRONG, ElementAttachment.VERY_STRONG
    };

    public StaffSelection {
        if (!valid(false, elementIndex)) elementIndex = 0;
        if (!valid(true, amountIndex)) amountIndex = 0;
        if (mode == null) mode = ReactionMode.NORMAL;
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

    public StaffSelection choose(boolean amounts, int index) {
        if (!valid(amounts, index)) return this;
        return amounts ? new StaffSelection(elementIndex, index, mode) : new StaffSelection(index, amountIndex, mode);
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
