package com.github.tartaricacid.touhoulittlemaid.mixin.client;

import com.github.tartaricacid.touhoulittlemaid.client.init.InitEntitiesRender;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 26.4 stores renderer providers in a client registry, so vanilla entries can no longer be overwritten by
 * registering them again. The three vanilla replacements are swapped in when the renderers are created.
 */
@Mixin(EntityRenderers.class)
public class EntityRenderersMixin {
    @WrapOperation(
            method = "createEntityRenderers",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Registry;getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;"))
    private static Object tlm$replaceVanillaRenderer(Registry<?> registry, ResourceKey<?> key, Operation<Object> original) {
        Object replacement = InitEntitiesRender.getVanillaReplacement(key.identifier());
        return replacement != null ? replacement : original.call(registry, key);
    }
}
