package com.github.tartaricacid.touhoulittlemaid.event;

import net.minecraft.client.Minecraft;

public class ClientTickEvent {
    private static int tickCount;
    private static int refreshRate = 60;

    public static void onClientTick(Minecraft client) {
        tickCount++;
        refreshRate = Math.max(1, (int) client.getWindow().getActiveVideoMode().getRefreshRate());
    }

    public static int getTickCount() {
        return tickCount;
    }

    public static int getRefreshRate() {
        return refreshRate;
    }
}
