package com.github.tartaricacid.touhoulittlemaid.gametest.client;

import com.github.tartaricacid.touhoulittlemaid.config.ServerRuleConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.TankBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.FurnaceBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.CraftingTableBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.EnderChestBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BigBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.MiddleBackpack;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.SmallBackpack;
import com.github.tartaricacid.touhoulittlemaid.TouhouLittleMaid;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.maid.ai.AIChatScreen;
import com.github.tartaricacid.touhoulittlemaid.client.gui.entity.model.MaidModelGui;
import com.github.tartaricacid.touhoulittlemaid.client.resource.loader.CustomPackLoader;
import com.github.tartaricacid.touhoulittlemaid.config.subconfig.AIConfig;
import com.github.tartaricacid.touhoulittlemaid.entity.backpack.BackpackManager;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.TabIndex;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Plays through the player facing features on a real client. Built and run only by CI (-PwithClientTests).
 */
public class MaidClientScenario implements FabricClientGameTest {
    private final List<String> problems = new ArrayList<>();
    private int maidId;

    @Override
    public void runTest(ClientGameTestContext context) {
        MixinEnvironment.getCurrentEnvironment().audit();
        TouhouLittleMaid.LOGGER.info("SCENARIO mixin audit finished");

        context.runOnClient(client -> {
            check(!AIConfig.STT_ENABLED.get(), "STT is enabled by default");
            check(!CustomPackLoader.MAID_MODELS.getModelIdSet().isEmpty(), "no maid models loaded");
            TouhouLittleMaid.LOGGER.info("SCENARIO models {}", CustomPackLoader.MAID_MODELS.getModelIdSet().size());
        });

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(60);
            context.runOnClient(client -> {
                check(!ServerRuleConfig.get(AIConfig.LLM_ENABLED), "LLM is enabled by default");
                check(!ServerRuleConfig.get(AIConfig.TTS_ENABLED), "TTS is enabled by default");
            });
            world.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                EntityMaid maid = new EntityMaid(player.level());
                maid.setPos(player.getX(), player.getY(), player.getZ() + 3);
                maid.setNoAi(true);
                player.level().addFreshEntity(maid);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.CAKE));
                maid.mobInteract(player, InteractionHand.MAIN_HAND);
                check(maid.isOwnedBy(player), "cake did not tame the maid");
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                maidId = maid.getId();
            });
            context.waitTicks(40);
            step("maid", () -> shot(context, "world_maid"));

            step("chat key", () -> {
                context.getInput().pressKey(options -> options.keyChat);
                context.waitTicks(3);
                String shown = context.computeOnClient(client -> String.valueOf(client.gui.screen()));
                check(shown.contains("ChatScreen") && !shown.contains("touhoulittlemaid"), "the chat key opened " + shown);
                context.setScreen(() -> null);
                context.waitTicks(2);
            });

            step("skins", () -> {
                List<String> ids = context.computeOnClient(client -> CustomPackLoader.MAID_MODELS.getModelIdSet().stream().sorted().toList());
                for (int i = 0; i < ids.size(); i++) {
                    String id = ids.get(i);
                    onMaid(world, maid -> maid.setModelId(id));
                    context.waitTicks(3);
                    if (i % Math.max(1, ids.size() / 6) == 0) {
                        shot(context, "skin_" + id.replace(':', '_'));
                    }
                    String seen = context.computeOnClient(client -> clientMaid(client).getModelId());
                    check(id.equals(seen), "client shows skin " + seen + " instead of " + id);
                }
            });

            for (int tab : new int[]{TabIndex.MAIN, TabIndex.TASK_CONFIG, TabIndex.MAID_CONFIG, TabIndex.BAUBLE}) {
                step("tab " + tab, () -> openMenu(context, world, maid -> {
                }, tab, "tab_" + tab));
            }
            for (Identifier id : List.of(SmallBackpack.ID, MiddleBackpack.ID, BigBackpack.ID, EnderChestBackpack.ID,
                    CraftingTableBackpack.ID, FurnaceBackpack.ID, TankBackpack.ID)) {
                step("backpack " + id, () -> openMenu(context, world,
                        maid -> maid.setMaidBackpackType(BackpackManager.findBackpack(id).orElseThrow()), TabIndex.MAIN,
                        "backpack_" + id.getPath()));
                step("backpack in world " + id, () -> shot(context, "world_backpack_" + id.getPath()));
            }

            step("model gui", () -> screen(context, "model_gui", client -> new MaidModelGui(clientMaid(client))));
            step("ai chat gui", () -> screen(context, "ai_chat", client -> new AIChatScreen(clientMaid(client))));

            step("spanish", () -> {
                context.runOnClient(client -> {
                    client.options.languageCode = "es_es";
                    client.getLanguageManager().setSelected("es_es");
                    client.reloadResourcePacks();
                });
                context.waitTicks(200);
                openMenu(context, world, maid -> {
                }, TabIndex.MAID_CONFIG, "spanish");
            });

            step("furniture", () -> {
                world.getServer().runOnServer(server -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    BlockPos origin = player.blockPosition().offset(-6, 0, 6);
                    int i = 0;
                    for (Block block : BuiltInRegistries.BLOCK) {
                        if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(TouhouLittleMaid.MOD_ID)) {
                            player.level().setBlock(origin.offset(i % 7 * 2, i / 7 * 2, i / 7 * 2), block.defaultBlockState(), 2);
                            i++;
                        }
                    }
                });
                context.waitTicks(20);
                shot(context, "world_furniture");
            });

            step("items", () -> {
                int count = world.getServer().computeOnServer(server -> {
                    ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                    int i = 0;
                    for (var item : BuiltInRegistries.ITEM) {
                        if (BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(TouhouLittleMaid.MOD_ID)) {
                            player.getInventory().setItem(i++ % 36, new ItemStack(item));
                        }
                    }
                    return i;
                });
                TouhouLittleMaid.LOGGER.info("SCENARIO items {}", count);
                context.waitTicks(20);
                screen(context, "inventory", client -> new net.minecraft.client.gui.screens.inventory.InventoryScreen(client.player));
            });

            step("entities", () -> {
                for (var type : BuiltInRegistries.ENTITY_TYPE) {
                    Identifier key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                    if (key.getNamespace().equals(TouhouLittleMaid.MOD_ID)) {
                        step("summon " + key, () -> world.getServer().runCommand("execute at @p run summon " + key + " ~2 ~1 ~4"));
                        context.waitTicks(5);
                    }
                }
                context.waitTicks(20);
                shot(context, "world_entities");
            });
        }
        if (!problems.isEmpty()) {
            problems.forEach(problem -> TouhouLittleMaid.LOGGER.error("SCENARIO FAILED {}", problem));
            throw new AssertionError(String.join("; ", problems));
        }
        TouhouLittleMaid.LOGGER.info("SCENARIO PASSED");
    }

    private void check(boolean condition, String problem) {
        if (!condition) {
            problems.add(problem);
        }
    }

    private void step(String name, Runnable action) {
        TouhouLittleMaid.LOGGER.info("SCENARIO step {}", name);
        try {
            action.run();
        } catch (Exception | AssertionError e) {
            TouhouLittleMaid.LOGGER.error("SCENARIO step {} failed", name, e);
            problems.add(name + ": " + e);
        }
    }

    private EntityMaid clientMaid(Minecraft client) {
        return (EntityMaid) client.level.getEntity(maidId);
    }

    private void onMaid(TestSingleplayerContext world, java.util.function.Consumer<EntityMaid> action) {
        world.getServer().runOnServer(server -> action.accept((EntityMaid) server.getPlayerList().getPlayers().getFirst().level().getEntity(maidId)));
    }

    private void openMenu(ClientGameTestContext context, TestSingleplayerContext world,
                          java.util.function.Consumer<EntityMaid> prepare, int tab, String name) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            EntityMaid maid = (EntityMaid) player.level().getEntity(maidId);
            prepare.accept(maid);
            maid.openMaidGui(player, tab);
        });
        context.waitTicks(15);
        String shown = context.computeOnClient(client -> String.valueOf(client.gui.screen()));
        check(shown.contains("touhoulittlemaid"), name + " opened " + shown);
        shot(context, name);
        world.getServer().runOnServer(server -> server.getPlayerList().getPlayers().getFirst().closeContainer());
        context.waitTicks(5);
    }

    private void screen(ClientGameTestContext context, String name, Function<Minecraft, Screen> factory) {
        context.setScreen(() -> factory.apply(Minecraft.getInstance()));
        context.waitTicks(20);
        shot(context, name);
        context.setScreen(() -> null);
        context.waitTicks(2);
    }

    private void shot(ClientGameTestContext context, String name) {
        context.takeScreenshot(name);
    }
}
