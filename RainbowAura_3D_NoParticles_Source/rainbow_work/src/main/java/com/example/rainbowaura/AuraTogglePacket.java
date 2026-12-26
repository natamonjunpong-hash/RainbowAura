package com.example.rainbowaura;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class AuraTogglePacket {
    public AuraTogglePacket() {}

    public static void encode(AuraTogglePacket msg, FriendlyByteBuf buf) {}
    public static AuraTogglePacket decode(FriendlyByteBuf buf) { return new AuraTogglePacket(); }

    public static void handle(AuraTogglePacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (context.getSender() != null) {
                ServerAuraHandler.toggle(context.getSender());
            }
        });
        context.setPacketHandled(true);
    }
}
