package com.example.rainbowaura;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = RainbowAuraMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientTickHandler {
    private ClientTickHandler() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        while (ClientKeys.TOGGLE_AURA.consumeClick()) {
            NetworkHandler.CHANNEL.sendToServer(new AuraTogglePacket());
        }
        while (ClientKeys.BURST_AURA.consumeClick()) {
            NetworkHandler.CHANNEL.sendToServer(new AuraBurstPacket());
        }
    }
}
