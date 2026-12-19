package com.chinaex123.elemental_conflux.common.reaction;

import javax.annotation.Nullable;

public enum ReactionState {

    /**
     * 由原激化（雷 + 草）创建；施加雷触发超激化，施加草触发蔓激化。
     */
    QUICKEN("quicken"),

    /**
     * 由燃烧（火 + 草）创建；持续燃烧直到草元素消耗完。
     */
    BURNING("burning"),

    /**
     * 由感电（水 + 雷）创建；水雷共存，每秒各扣 0.4U，直到一方不足 0.4U。
     */
    ELECTRO_CHARGED("electro_charged"),

    /**
     * 由月感电（水 + 雷，月环境）创建；水雷共存，由雷暴云每 2 秒攻击并各扣 0.4U。
     */
    LUNAR_CHARGED("lunar_charged");

    private final String id;

    ReactionState(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    @Nullable
    public static ReactionState byId(String id) {
        for (ReactionState state : values()) {
            if (state.id.equals(id)) {
                return state;
            }
        }
        return null;
    }
}
