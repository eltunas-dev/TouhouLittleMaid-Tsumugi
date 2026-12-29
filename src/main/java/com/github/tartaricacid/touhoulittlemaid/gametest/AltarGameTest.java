package com.github.tartaricacid.touhoulittlemaid.gametest;

import com.github.tartaricacid.touhoulittlemaid.api.block.IMultiBlock;
import com.github.tartaricacid.touhoulittlemaid.block.BlockAltar;
import com.github.tartaricacid.touhoulittlemaid.block.BlockMaidBed;
import com.github.tartaricacid.touhoulittlemaid.block.multiblock.MultiBlockManager;
import com.github.tartaricacid.touhoulittlemaid.blockentity.BlockEntityAltar;
import com.github.tartaricacid.touhoulittlemaid.data.PowerAttachment;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityBox;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitBlocks;
import com.github.tartaricacid.touhoulittlemaid.init.InitDataAttachment;
import com.github.tartaricacid.touhoulittlemaid.init.InitItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The altar as a player uses it: build the shrine, tap it with a gohei, put the items on the pillars.
 */
public class AltarGameTest {
    @GameTest
    public void altarFacingNorthSummonsAMaid(GameTestHelper helper) {
        summonMaid(helper, Direction.NORTH);
    }

    @GameTest
    public void altarFacingEastSummonsAMaid(GameTestHelper helper) {
        summonMaid(helper, Direction.EAST);
    }

    @GameTest
    public void altarFacingSouthCraftsACamera(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper);
        BlockPos core = craft(helper, player, Direction.SOUTH, Items.QUARTZ_BLOCK, Items.QUARTZ_BLOCK, Items.QUARTZ_BLOCK,
                Items.QUARTZ_BLOCK, Items.OBSIDIAN, Items.OBSIDIAN);
        boolean crafted = level.getEntitiesOfClass(ItemEntity.class, new AABB(core).inflate(12)).stream()
                .anyMatch(entity -> entity.getItem().is(InitItems.CAMERA));
        helper.assertTrue(crafted, "the altar did not craft a camera");
        helper.succeed();
    }

    @GameTest
    public void onlyTheHeadOfAMaidBedDropsTheBed(GameTestHelper helper) {
        BlockState bed = InitBlocks.PINK_MAID_BED.defaultBlockState();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        int head = Block.getDrops(bed.setValue(BlockMaidBed.PART, BedPart.HEAD), helper.getLevel(), pos, null, null, ItemStack.EMPTY).size();
        int foot = Block.getDrops(bed.setValue(BlockMaidBed.PART, BedPart.FOOT), helper.getLevel(), pos, null, null, ItemStack.EMPTY).size();
        helper.assertTrue(head == 1 && foot == 0, "bed drops: head " + head + ", foot " + foot);
        helper.succeed();
    }

    private static void summonMaid(GameTestHelper helper, Direction direction) {
        ServerPlayer player = player(helper);
        BlockPos core = craft(helper, player, direction, Items.DIAMOND, Items.LAPIS_LAZULI, Items.GOLD_INGOT,
                Items.REDSTONE, Items.IRON_INGOT, Items.COAL);
        List<EntityBox> boxes = helper.getLevel().getEntitiesOfClass(EntityBox.class, new AABB(core).inflate(12));
        helper.assertTrue(boxes.size() == 1, "expected one cake box, found " + boxes.size());
        helper.assertTrue(boxes.getFirst().getFirstPassenger() instanceof EntityMaid, "the cake box is empty");
        float power = player.getAttachedOrCreate(InitDataAttachment.POWER_NUM).get();
        helper.assertTrue(Math.abs(power - 4.5F) < 0.001F, "power left: " + power);
        helper.succeed();
    }

    @SuppressWarnings("removal")
    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setAttached(InitDataAttachment.POWER_NUM, new PowerAttachment(5));
        return player;
    }

    private static BlockPos craft(GameTestHelper helper, ServerPlayer player, Direction direction, Item... items) {
        ServerLevel level = helper.getLevel();
        IMultiBlock altar = MultiBlockManager.getMultiBlockList().getFirst();
        // High above the test floor, so neighbouring tests cannot interfere
        BlockPos core = helper.absolutePos(new BlockPos(0, 40, 0));
        BlockPos start = core.offset(altar.getCenterPos(direction));
        StructureTemplate template = altar.getTemplate(level, direction);
        var blocks = template.palettes.getFirst().blocks();
        helper.assertTrue(!blocks.isEmpty(), "the altar structure is missing");
        for (var block : blocks) {
            level.setBlock(start.offset(block.pos()), block.state(), Block.UPDATE_CLIENTS);
        }

        ItemStack gohei = new ItemStack(InitItems.HAKUREI_GOHEI);
        player.setItemInHand(InteractionHand.MAIN_HAND, gohei);
        gohei.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit(core)));
        helper.assertTrue(level.getBlockEntity(core) instanceof BlockEntityAltar, "the gohei did not build the altar");

        List<BlockPos> pillars = ((BlockEntityAltar) level.getBlockEntity(core)).getCanPlaceItemPosList().getData();
        helper.assertTrue(pillars.size() == items.length, "item pillars: " + pillars.size());
        for (int i = 0; i < items.length; i++) {
            BlockPos pillar = pillars.get(i);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items[i]));
            BlockState state = level.getBlockState(pillar);
            ((BlockAltar) state.getBlock()).useItemOn(player.getMainHandItem(), state, level, pillar, player,
                    InteractionHand.MAIN_HAND, hit(pillar));
        }
        return core;
    }

    private static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
    }
}
