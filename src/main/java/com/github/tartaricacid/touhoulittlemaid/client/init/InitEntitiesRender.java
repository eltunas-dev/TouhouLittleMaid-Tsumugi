package com.github.tartaricacid.touhoulittlemaid.client.init;

import java.util.Map;
import java.util.HashMap;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import com.github.tartaricacid.touhoulittlemaid.client.model.DebugFloorModel;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.blockentity.*;
import com.github.tartaricacid.touhoulittlemaid.client.renderer.entity.*;
import com.github.tartaricacid.touhoulittlemaid.entity.item.*;
import com.github.tartaricacid.touhoulittlemaid.entity.monster.EntityFairy;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityDanmaku;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.EntityThrowPowerPoint;
import com.github.tartaricacid.touhoulittlemaid.entity.projectile.MaidFishingHook;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

public final class InitEntitiesRender {
    private static final Map<Identifier, EntityRendererProvider<?>> VANILLA_REPLACEMENTS = new HashMap<>();

    @Nullable
    public static EntityRendererProvider<?> getVanillaReplacement(Identifier entityId) {
        return VANILLA_REPLACEMENTS.get(entityId);
    }

    private static <T extends Entity> EntityRendererProvider<T> provider(EntityRendererProvider<T> provider) {
        return provider;
    }

    private static <T extends Entity> void entity(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
    }

    private static <T extends BlockEntity, S extends BlockEntityRenderState> void blockEntity(
            BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), provider);
    }

    public static void onEntityRenderers() {
        entity(EntityMaid.TYPE, EntityMaidRenderer::new);
        entity(EntityChair.TYPE, EntityChairRenderer::new);
        entity(EntityFairy.TYPE, EntityFairyRenderer::new);
        entity(EntityDanmaku.TYPE, EntityDanmakuRenderer::new);
        entity(EntityPowerPoint.TYPE, EntityPowerPointRenderer::new);
        entity(EntityExtinguishingAgent.TYPE, EntityExtinguishingAgentRenderer::new);
        entity(EntityBox.TYPE, EntityBoxRender::new);
        entity(EntityThrowPowerPoint.TYPE, ThrownItemRenderer::new);
        entity(EntityTombstone.TYPE, EntityTombstoneRenderer::new);
        entity(EntitySit.TYPE, EntitySitRenderer::new);
        entity(EntityBroom.TYPE, EntityBroomRender::new);
        entity(MaidFishingHook.TYPE, MaidFishingHookRenderer::new);

        // 原版替换三渲染器（行为基准同款）：包装器形态，开关关闭时完整委托原版渲染器，
        // 每帧读 VanillaConfig 开关，改配置即时生效无需重启
        VANILLA_REPLACEMENTS.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.SLIME), provider(EntityYukkuriSlimeRender::new));
        VANILLA_REPLACEMENTS.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.MAGMA_CUBE), provider(EntityMarisaYukkuriSlimeRender::new));
        VANILLA_REPLACEMENTS.put(BuiltInRegistries.ENTITY_TYPE.getKey(EntityTypes.EXPERIENCE_ORB), provider(ReplaceExperienceOrbRenderer::new));

        blockEntity(InitBlocks.ALTAR_BE, AltarRenderer::new);
        blockEntity(InitBlocks.STATUE_BE, StatueRenderer::new);
        blockEntity(InitBlocks.GARAGE_KIT_BE, GarageKitRenderer::new);
        blockEntity(InitBlocks.GOMOKU_BE, GomokuRenderer::new);
        blockEntity(InitBlocks.CCHESS_BE, CChessRenderer::new);
        blockEntity(InitBlocks.WCHESS_BE, WChessRenderer::new);
        blockEntity(InitBlocks.KEYBOARD_BE, KeyboardRenderer::new);
        blockEntity(InitBlocks.BOOKSHELF_BE, BookshelfRenderer::new);
        blockEntity(InitBlocks.COMPUTER_BE, ComputerRenderer::new);
        blockEntity(InitBlocks.SHRINE_BE, ShrineRenderer::new);
        blockEntity(InitBlocks.PICNIC_MAT_BE, PicnicMatRender::new);
        blockEntity(InitBlocks.MAID_BED_BE, MaidBedRenderer::new);
        blockEntity(InitBlocks.SNACK_CABINET_BE, SnackCabinetRenderer::new);
    }

    public static void onRegisterLayers() {
        ModelLayerRegistry.registerModelLayer(DebugFloorModel.LAYER, DebugFloorModel::createBodyLayer);
    }
}
