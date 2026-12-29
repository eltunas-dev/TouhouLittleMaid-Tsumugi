package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.Map;

/**
 * A texture whose image comes from this mod rather than from a resource pack.
 * <p>
 * Since 26.4 the texture manager stores providers and only hands out GPU handles, so the instances registered
 * here are remembered to answer size queries by id.
 */
public abstract class SizeTexture extends TextureProvider2d {
    private static final Map<Identifier, SizeTexture> REGISTERED = Maps.newConcurrentMap();
    private final Identifier resourceId;

    public SizeTexture(Identifier resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * Registers the texture and uploads it at once. Must run on the render thread.
     */
    public static void registerAndLoad(Identifier id, SizeTexture texture) {
        RenderSystem.assertOnRenderThread();
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        REGISTERED.put(id, texture);
        manager.registerProvider(id, texture);
        // The first lookup loads and uploads the image
        manager.getTexture(id);
    }

    @Nullable
    public static SizeTexture get(Identifier id) {
        return REGISTERED.get(id);
    }

    public Identifier resourceId() {
        return resourceId;
    }

    @Override
    public TextureContents prepareState(ResourceManager manager, Identifier id) throws IOException {
        return loadContents(manager);
    }

    protected abstract TextureContents loadContents(ResourceManager manager) throws IOException;

    /**
     * 获取材质宽度
     *
     * @return 宽度（像素）
     */
    abstract public int getWidth();

    /**
     * 获取材质高度
     *
     * @return 高度（像素）
     */
    abstract public int getHeight();

    /**
     * 给定路径的文件是否存在
     *
     * @return 存在与否
     */
    abstract public boolean isExist();
}
