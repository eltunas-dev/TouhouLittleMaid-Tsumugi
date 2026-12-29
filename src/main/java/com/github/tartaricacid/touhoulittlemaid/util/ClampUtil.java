package com.github.tartaricacid.touhoulittlemaid.util;

/**
 * 26.4 removed {@code Mth.clamp}. {@link Math#clamp} throws when min &gt; max, while the old vanilla
 * helper simply returned a bound, and several GUI paths rely on that (empty lists give max = -1).
 */
public final class ClampUtil {
    private ClampUtil() {
    }

    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }
}
