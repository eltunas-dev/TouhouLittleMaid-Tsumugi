package com.github.tartaricacid.touhoulittlemaid.init;

import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.poi.MaidPoiManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;

public class InitPoi {
    public static void init() {

    }

    public static final PoiType MAID_BED = register("maid_bed", MaidPoiManager.getMaidBed());
    public static final PoiType JOY_BLOCK = register("joy_block", MaidPoiManager.getJoyBlock());
    public static final PoiType HOME_MEAL_BLOCK = register("home_meal", MaidPoiManager.getHomeMeal());
    public static final PoiType SCARECROW = register("scarecrow", MaidPoiManager.getScarecrow());

    private static PoiType register(String id, PoiType type) {
        ResourceKey<PoiType> key = ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE,
                Identifier.fromNamespaceAndPath(TouhouLittleMaid.MOD_ID, id));
        // Vanilla's own helper also fills the block state lookup that PoiManager relies on
        return PoiTypes.register(key, type.matchingStates(), type.maxTickets(), type.validRange()).value();
    }
}