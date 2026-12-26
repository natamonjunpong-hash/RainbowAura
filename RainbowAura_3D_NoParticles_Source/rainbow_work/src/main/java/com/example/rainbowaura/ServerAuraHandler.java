package com.example.rainbowaura;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = RainbowAuraMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerAuraHandler {
    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> LAST_BURST = new ConcurrentHashMap<>();

    private ServerAuraHandler() {}

    public static void toggle(ServerPlayer player) {
        UUID id = player.getUUID();
        boolean active;
        if (ACTIVE.remove(id)) active = false;
        else { ACTIVE.add(id); active = true; }
        AuraSyncPacket.syncToTracking(player, active, false);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                active ? "§bArcane Aura: §aON" : "§bArcane Aura: §cOFF"), true);
    }

    public static void burst(ServerPlayer player) {
        long now = player.level().getGameTime();
        long previous = LAST_BURST.getOrDefault(player.getUUID(), -10000L);
        if (now - previous < 100) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§cAura Burst is recharging!"), true);
            return;
        }
        LAST_BURST.put(player.getUUID(), now);
        AuraSyncPacket.syncToTracking(player, ACTIVE.contains(player.getUUID()), true);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§b✦ Arcane Burst!"), true);
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer watcher) {
            boolean active = ACTIVE.contains(target.getUUID());
            NetworkHandler.CHANNEL.send(net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> watcher),
                    new AuraSyncPacket(target.getUUID(), active, false));
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
        LAST_BURST.remove(event.getEntity().getUUID());
    }
}
