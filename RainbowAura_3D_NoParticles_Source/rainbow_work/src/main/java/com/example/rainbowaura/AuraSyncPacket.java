package com.example.rainbowaura;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.UUID;
import java.util.function.Supplier;

public class AuraSyncPacket {
    private final UUID playerId;
    private final boolean active;
    private final boolean burst;

    public AuraSyncPacket(UUID playerId, boolean active, boolean burst) {
        this.playerId = playerId;
        this.active = active;
        this.burst = burst;
    }

    public static void encode(AuraSyncPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.playerId);
        buf.writeBoolean(msg.active);
        buf.writeBoolean(msg.burst);
    }

    public static AuraSyncPacket decode(FriendlyByteBuf buf) {
        return new AuraSyncPacket(buf.readUUID(), buf.readBoolean(), buf.readBoolean());
    }

    public static void handle(AuraSyncPacket msg, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            if (net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient()) {
                ClientAuraState.apply(msg.playerId, msg.active, msg.burst);
            }
        });
        context.setPacketHandled(true);
    }

    public static void syncToTracking(ServerPlayer player, boolean active, boolean burst) {
        NetworkHandler.CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new AuraSyncPacket(player.getUUID(), active, burst));
    }
}
