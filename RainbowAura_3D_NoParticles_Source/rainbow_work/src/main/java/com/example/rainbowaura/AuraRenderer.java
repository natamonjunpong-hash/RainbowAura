package com.example.rainbowaura;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = RainbowAuraMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AuraRenderer {
    private AuraRenderer() {}

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) ClientAuraState.tick();
    }

    @SubscribeEvent
    public static void render(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        boolean active = ClientAuraState.isActive(player.getUUID());
        float burst = ClientAuraState.burstProgress(player.getUUID());
        if (!active && burst <= 0) return;

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        // RenderPlayerEvent's pose is already at the player's world position.
        VertexConsumer out = event.getMultiBufferSource().getBuffer(RenderType.lines());
        Matrix4f mat = pose.last().pose();
        Matrix3f normal = pose.last().normal();
        float time = (player.tickCount + event.getPartialTick()) * 0.025F;
        float expand = burst > 0 ? burst * 0.8F : 0;
        float alpha = burst > 0 ? 1.0F : 0.88F;

        if (active) {
            // Two fine magic circles around the feet, with radial rune marks.
            ring(out, mat, normal, 0.06F, 1.05F, 96, time, 0.18F, 0.62F, 1.0F, alpha);
            ring(out, mat, normal, 0.10F, 0.82F, 72, -time * 1.35F, 0.35F, 0.78F, 1.0F, alpha);
            runeMarks(out, mat, normal, time);
            // Floating tilted rings around the torso.
            tiltedRing(out, mat, normal, 0.95F, 0.72F, 0.18F, time * 0.8F, 0.2F, 0.72F, 1.0F, alpha);
            tiltedRing(out, mat, normal, 1.28F, 0.88F, -0.22F, -time, 0.28F, 0.85F, 1.0F, alpha);
        }
        if (burst > 0) {
            float r = 1.15F + expand * 1.8F;
            ring(out, mat, normal, 0.12F + expand, r, 100, time * 2.5F, 0.45F, 0.82F, 1.0F, 1.0F - burst * 0.25F);
            ring(out, mat, normal, 0.45F + expand, r * 0.72F, 80, -time * 2.0F, 0.15F, 0.5F, 1.0F, 1.0F - burst * 0.25F);
        }
        pose.popPose();
    }

    private static void ring(VertexConsumer out, Matrix4f m, Matrix3f n, float y, float radius, int steps,
                             float rotation, float red, float green, float blue, float alpha) {
        for (int i = 0; i < steps; i++) {
            float a1 = (float)(Math.PI * 2 * i / steps) + rotation;
            float a2 = (float)(Math.PI * 2 * (i + 1) / steps) + rotation;
            line(out, m, n, (float)Math.cos(a1)*radius, y, (float)Math.sin(a1)*radius,
                    (float)Math.cos(a2)*radius, y, (float)Math.sin(a2)*radius, red, green, blue, alpha);
        }
    }

    private static void runeMarks(VertexConsumer out, Matrix4f m, Matrix3f n, float rotation) {
        for (int i = 0; i < 16; i++) {
            float a = (float)(Math.PI * 2 * i / 16) + rotation;
            float x = (float)Math.cos(a), z = (float)Math.sin(a);
            float tx = -z, tz = x;
            float r1 = 0.88F, r2 = 1.02F;
            line(out,m,n,x*r1,0.075F,z*r1,x*r2,0.075F,z*r2,0.35F,0.78F,1.0F,0.95F);
            // Small angular glyphs around the outer ring, not particles.
            line(out,m,n,x*0.91F,0.078F,z*0.91F,(x*0.96F+tx*0.035F),0.078F,(z*0.96F+tz*0.035F),0.55F,0.88F,1.0F,0.95F);
            line(out,m,n,x*0.96F,0.078F,z*0.96F,(x*0.96F-tx*0.035F),0.078F,(z*0.96F-tz*0.035F),0.55F,0.88F,1.0F,0.95F);
        }
    }

    private static void tiltedRing(VertexConsumer out, Matrix4f m, Matrix3f n, float y, float radius,
                                   float tilt, float rotation, float red, float green, float blue, float alpha) {
        int steps = 72;
        for (int i = 0; i < steps; i++) {
            double a1 = Math.PI * 2 * i / steps + rotation;
            double a2 = Math.PI * 2 * (i + 1) / steps + rotation;
            float x1=(float)Math.cos(a1)*radius, z1=(float)Math.sin(a1)*radius;
            float x2=(float)Math.cos(a2)*radius, z2=(float)Math.sin(a2)*radius;
            float yy1=y + x1*(float)Math.sin(tilt), yy2=y + x2*(float)Math.sin(tilt);
            line(out,m,n,x1,yy1,z1,x2,yy2,z2,red,green,blue,alpha);
        }
    }

    private static void line(VertexConsumer out, Matrix4f m, Matrix3f n,
                             float x1,float y1,float z1,float x2,float y2,float z2,
                             float r,float g,float b,float a) {
        out.vertex(m,x1,y1,z1).color(r,g,b,a).normal(n,0,1,0).endVertex();
        out.vertex(m,x2,y2,z2).color(r,g,b,a).normal(n,0,1,0).endVertex();
    }
}
