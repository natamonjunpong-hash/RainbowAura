package com.example.rainbowaura;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AuraBurstPacket {
    public AuraBurstPacket() {}

    public static void encode(AuraBurstPacket msg, FriendlyByteBuf buf) {}
    public static AuraBurstPacket decode(FriendlyByteBuf buf) { return new AuraBurstPacket(); }

    public static void handle(AuraBurstPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                ServerAuraHandler.burst(context.getSender());
            }
        });
        context.setPacketHandled(true);
    }
}
