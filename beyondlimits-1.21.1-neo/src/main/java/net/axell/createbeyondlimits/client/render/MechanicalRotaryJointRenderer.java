package net.axell.createbeyondlimits.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.axell.createbeyondlimits.block.entity.MechanicalRotaryJointBlockEntity;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public class MechanicalRotaryJointRenderer implements BlockEntityRenderer<MechanicalRotaryJointBlockEntity> {

    public MechanicalRotaryJointRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MechanicalRotaryJointBlockEntity be, float partialTicks, PoseStack ms,
                       MultiBufferSource buffer, int light, int overlay) {
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        float speed = be.getSpeed();
        float time = AnimationTickHolder.getRenderTime(be.getLevel());

        // 1. Standard Create gear rotation:
        // (time * speed) is the movement, the division by 10/3 creates the gear ratio speed.
        float angle = (time * speed * 3f / 10f) % 360;

        // 2. The alignment math:
        // This uses the block's position to ensure the "teeth" phase is always
        // consistent with neighboring gears.
        float offset = ((be.getBlockPos().getX() + be.getBlockPos().getY() + be.getBlockPos().getZ()) % 2) == 0 ? 0 : 22.5f;

        // If it's a "Large Cog" (32 teeth), the offset step is different:
        if (com.simibubi.create.content.kinetics.simpleRelays.ICogWheel.isLargeCog(be.getBlockState())) {
            offset = ((be.getBlockPos().getX() + be.getBlockPos().getY() + be.getBlockPos().getZ()) % 2) == 0 ? 0 : 11.25f;
        }

        ms.mulPose(Axis.YP.rotationDegrees(angle + offset));

        ms.translate(-0.5, -0.5, -0.5);

        CachedBuffers.partial(CBLPartialModels.ROTARY_JOINT_COG, be.getBlockState())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        ms.popPose();
    }
}