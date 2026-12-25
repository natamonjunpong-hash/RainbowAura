package com.example.rainbowaura;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.awt.Color;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = RainbowAuraMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerAuraHandler {
    private static final Set<UUID> ACTIVE = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Long> LAST_BURST = new ConcurrentHashMap<>();
    private static long animationTick = 0;

    private ServerAuraHandler() {}

    public static void toggle(ServerPlayer player) {
        UUID id = player.getUUID();
        if (ACTIVE.remove(id)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§dRainbow Aura: §cOFF"), true);
        } else {
            ACTIVE.add(id);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§dRainbow Aura: §aON"), true);
        }
    }

    public static void burst(ServerPlayer player) {
        long now = player.level().getGameTime();
        long previous = LAST_BURST.getOrDefault(player.getUUID(), -10000L);
        if (now - previous < 100) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("§cAura Burst is recharging!"), true);
            return;
        }
        LAST_BURST.put(player.getUUID(), now);
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position();

        // Three expanding-looking rainbow rings at different heights.
        for (int ring = 0; ring < 3; ring++) {
            double radius = 1.0 + ring * 0.65;
            double y = 0.15 + ring * 0.55;
            int points = 48;
            for (int i = 0; i < points; i++) {
                double angle = (Math.PI * 2.0 * i / points) + ring * 0.25;
                DustParticleOptions dust = rainbow((float)i / points, 1.35F);
                level.sendParticles(dust,
                        pos.x + Math.cos(angle) * radius, pos.y + y,
                        pos.z + Math.sin(angle) * radius,
                        1, 0, 0, 0, 0);
            }
        }

        // Rising sparks around the player.
        for (int i = 0; i < 90; i++) {
            double angle = i * 2.399963229728653;
            double radius = 0.35 + (i % 12) * 0.105;
            double y = 0.2 + (i % 18) * 0.12;
            level.sendParticles(rainbow((float)i / 90F, 1.1F),
                    pos.x + Math.cos(angle) * radius, pos.y + y,
                    pos.z + Math.sin(angle) * radius,
                    1, 0, 0, 0, 0);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("§d✦ Rainbow Aura Burst!"), true);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (!ACTIVE.contains(player.getUUID())) return;
        if (player.tickCount % 2 != 0) return;

        ServerLevel level = player.serverLevel();
        Vec3 p = player.position();
        float phase = (animationTick % 360L) / 360F;

        // Ground magic circle.
        for (int i = 0; i < 28; i++) {
            double a = Math.PI * 2 * i / 28.0 + animationTick * 0.025;
            double r = 1.05;
            level.sendParticles(rainbow((i / 28F + phase) % 1F, 0.95F),
                    p.x + Math.cos(a) * r, p.y + 0.08,
                    p.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }

        // Floating orbit ring around torso.
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16.0 - animationTick * 0.045;
            double y = 0.65 + Math.sin(a * 2 + animationTick * 0.035) * 0.42;
            double r = 0.72;
            level.sendParticles(rainbow((i / 16F + phase * 1.8F) % 1F, 1.15F),
                    p.x + Math.cos(a) * r, p.y + y,
                    p.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }

        // Small ascending arcane motes.
        for (int i = 0; i < 5; i++) {
            double a = animationTick * 0.07 + i * (Math.PI * 2 / 5);
            double y = 0.35 + ((animationTick * 0.035 + i * 0.19) % 1.65);
            double r = 0.85 + Math.sin(animationTick * 0.04 + i) * 0.12;
            level.sendParticles(rainbow((phase + i * 0.2F) % 1F, 0.8F),
                    p.x + Math.cos(a) * r, p.y + y,
                    p.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE.remove(event.getEntity().getUUID());
        LAST_BURST.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel) {
            animationTick++;
        }
    }

    private static DustParticleOptions rainbow(float hue, float scale) {
        int rgb = Color.HSBtoRGB(hue - (float)Math.floor(hue), 0.88F, 1.0F);
        float r = ((rgb >> 16) & 255) / 255F;
        float g = ((rgb >> 8) & 255) / 255F;
        float b = (rgb & 255) / 255F;
        return new DustParticleOptions(new Vector3f(r, g, b), scale);
    }
}
