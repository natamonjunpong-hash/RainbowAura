package com.example.rainbowaura;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(RainbowAuraMod.MODID, "main"))
            .networkProtocolVersion(() -> VERSION)
            .clientAcceptedVersions(VERSION::equals)
            .serverAcceptedVersions(VERSION::equals)
            .simpleChannel();

    private static boolean registered = false;

    private NetworkHandler() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.messageBuilder(AuraTogglePacket.class, 0)
                .encoder(AuraTogglePacket::encode)
                .decoder(AuraTogglePacket::decode)
                .consumerMainThread(AuraTogglePacket::handle)
                .add();
        CHANNEL.messageBuilder(AuraBurstPacket.class, 1)
                .encoder(AuraBurstPacket::encode)
                .decoder(AuraBurstPacket::decode)
                .consumerMainThread(AuraBurstPacket::handle)
                .add();
    }
}
