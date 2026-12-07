package net.axell.createbeyondlimits.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.axell.createbeyondlimits.block.entity.SprinklerBlockEntity;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class SprinklerRenderer implements BlockEntityRenderer<SprinklerBlockEntity> {

    public SprinklerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(SprinklerBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        // 1. Draw the Base (Always static)
        CachedBuffers.partial(CBLPartialModels.SPRINKLER_BASE, be.getBlockState())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        // 2. Draw the Head
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);

        float rotation = 0.0f;
        float speed = be.getEffectiveSpeed();
        float absSpeed = Math.abs(speed);

        if (absSpeed > 0.01f) {
            // Clamp the visual speed to prevent the "blender" effect
            float visualSpeed = absSpeed >= 64f ? 64f : (absSpeed >= 32f ? 32f : 16f);

            // Use partialTicks for buttery smooth animation between server ticks
            float renderTime = be.getLevel().getGameTime() + partialTicks;

            // Standard Create Math: RPM to degrees per tick is RPM * 0.3
            // We multiply by Math.signum(speed) to ensure it spins the correct direction
            float degreesPerTick = visualSpeed * 0.3f * Math.signum(speed);

            // Calculate continuous rotation angle
            rotation = (renderTime * degreesPerTick) % 360f;
        }

        ms.mulPose(Axis.YP.rotationDegrees(rotation));

        // 🟢 PREVENT Z-FIGHTING: Apply a safe minute scale offset
        ms.scale(1.0001f, 1.0001f, 1.0001f);

        ms.translate(-0.5, 0, -0.5);

        CachedBuffers.partial(CBLPartialModels.SPRINKLER_HEAD, be.getBlockState())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        ms.popPose();
    }
}