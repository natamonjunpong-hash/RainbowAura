package com.example.rainbowaura;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = RainbowAuraMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientKeys {
    public static final KeyMapping TOGGLE_AURA = new KeyMapping(
            "key.rainbowaura.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.rainbowaura");
    public static final KeyMapping BURST_AURA = new KeyMapping(
            "key.rainbowaura.burst", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.rainbowaura");

    private ClientKeys() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_AURA);
        event.register(BURST_AURA);
    }

}
