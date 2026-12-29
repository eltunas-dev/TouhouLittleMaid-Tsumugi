package com.github.tartaricacid.touhoulittlemaid.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import static com.github.tartaricacid.touhoulittlemaid.util.IdentifierUtil.modLoc;

public class EnchantmentKeys {
    public static final ResourceKey<Enchantment> IMPEDING = registerKey("impeding");
    public static final ResourceKey<Enchantment> SPEEDY = registerKey("speedy");
    public static final ResourceKey<Enchantment> ENDERS_ENDER = registerKey("enders_ender");

    private static ResourceKey<Enchantment> registerKey(String name) {
        return ResourceKey.create(Registries.ENCHANTMENT, modLoc(name));
    }

    public static int getEnchantmentLevel(RegistryAccess access, ResourceKey<Enchantment> enchantmentResourceKey, ItemStack mainHandItem) {
        return EnchantmentHelper.getItemEnchantmentLevel(getEnchantmentHolder(access, enchantmentResourceKey), mainHandItem);
    }

    public static Holder<Enchantment> getEnchantmentHolder(RegistryAccess access, ResourceKey<Enchantment> enchantmentResourceKey) {
        return access.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantmentResourceKey);
    }
}
