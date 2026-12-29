package com.github.tartaricacid.touhoulittlemaid.client.gui;

import com.github.tartaricacid.touhoulittlemaid.client.entity.GeckoMaidEntity;
import com.github.tartaricacid.touhoulittlemaid.entity.item.EntityChair;
import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.geckolib3.geo.RenderContextManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 26.4 moved the inventory entity preview to {@code EntityPortraitWidget}, which always looks at the real cursor.
 * The mod screens pass their own look target, so the 26.1 behaviour is kept here.
 */
public final class InventoryEntityRender {
    private InventoryEntityRender() {
    }

    public static void extractEntityInInventoryFollowsMouse(GuiGraphicsExtractor graphics, int x0, int y0, int x1, int y1,
                                                            int size, float offsetY, float mouseX, float mouseY, LivingEntity entity) {
        RenderContextManager.setRenderingInInventory(true);
        try {
            float xAngle = (float) Math.atan(((x0 + x1) / 2.0F - mouseX) / 40.0F);
            float yAngle = (float) Math.atan(((y0 + y1) / 2.0F - mouseY) / 40.0F);
            Quaternionf rotation = new Quaternionf().rotateZ(Mth.PI);
            Quaternionf cameraRotation = new Quaternionf().rotateX(yAngle * 20.0F * Mth.DEG_TO_RAD);
            rotation.mul(cameraRotation);

            var renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity);
            EntityRenderState state = renderer.createRenderState(entity, 1.0F);
            state.shadowPieces.clear();
            state.outlineColor = 0;
            if (state instanceof LivingEntityRenderState living) {
                living.bodyRot = 180.0F + xAngle * 20.0F;
                living.yRot = xAngle * 20.0F;
                living.xRot = living.pose == Pose.FALL_FLYING ? 0.0F : -yAngle * 20.0F;
                living.boundingBoxWidth /= living.scale;
                living.boundingBoxHeight /= living.scale;
                living.scale = 1.0F;
            }
            Vector3f translation = new Vector3f(0.0F, state.boundingBoxHeight / 2.0F + offsetY, 0.0F);
            graphics.entity(state, size, translation, rotation, cameraRotation, x0, y0, x1, y1);

            // 以后如果移除了 EntityCache 机制，可以删掉这段
            if (entity instanceof EntityMaid maid) {
                var animatable = maid.getAttached(GeckoMaidEntity.TYPE);
                if (animatable != null && animatable.getLastUpdateTask() != null) {
                    animatable.getLastUpdateTask().start();
                }
            } else if (entity instanceof EntityChair chair) {
                if (chair.getAnimatableEntity().getLastUpdateTask() != null) {
                    chair.getAnimatableEntity().getLastUpdateTask().start();
                }
            }
        } finally {
            RenderContextManager.setRenderingInInventory(false);
        }
    }
}
