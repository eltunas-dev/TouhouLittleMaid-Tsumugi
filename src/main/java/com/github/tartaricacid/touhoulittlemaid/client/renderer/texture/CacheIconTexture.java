package com.github.tartaricacid.touhoulittlemaid.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.TextureContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;

public class CacheIconTexture extends SizeTexture {
    private final Identifier modelId;
    private final int width;
    private final int height;
    private NativeImage imageIn;

    public CacheIconTexture(Identifier modelId, NativeImage imageIn) {
        super(modelId);
        this.modelId = modelId;
        this.imageIn = imageIn;
        this.width = imageIn.getWidth();
        this.height = imageIn.getHeight();
    }

    // TextureContents 是 Closeable 并接管 image 的所有权，上传后置 null 释放内存。
    // 资源重载（F3+T）会再次调用 loadContents，此时 imageIn 已空、返回 missing——
    // 与之配套的自愈机制：包重载会重填缓存队列，下次打开模型 GUI 即重新生成图标。
    @Override
    protected TextureContents loadContents(ResourceManager manager) throws IOException {
        if (imageIn == null) {
            return TextureContents.createMissing();
        }
        NativeImage image = this.imageIn;
        this.imageIn = null;
        return new TextureContents(image, null);
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public boolean isExist() {
        return true;
    }

    public Identifier getModelId() {
        return modelId;
    }
}
