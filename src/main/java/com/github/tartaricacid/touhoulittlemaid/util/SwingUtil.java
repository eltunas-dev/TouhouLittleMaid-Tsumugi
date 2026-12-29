package com.github.tartaricacid.touhoulittlemaid.util;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/**
 * 26.4 folded {@code swinging}, {@code swingingArm} and {@code swingTime} into {@code LivingEntity.SwingState}.
 */
public final class SwingUtil {
    private SwingUtil() {
    }

    public static int getSwingTime(LivingEntity entity) {
        return entity.isSwinging() ? entity.swingState.ticks : 0;
    }

    public static InteractionHand getSwingingArm(LivingEntity entity) {
        var swing = entity.getCurrentSwing();
        return swing == null ? InteractionHand.MAIN_HAND : swing.hand();
    }
}
