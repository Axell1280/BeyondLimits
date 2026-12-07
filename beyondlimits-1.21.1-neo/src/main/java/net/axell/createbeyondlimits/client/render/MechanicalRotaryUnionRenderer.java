package net.axell.createbeyondlimits.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.axell.createbeyondlimits.block.entity.MechanicalRotaryUnionBlockEntity;
import net.axell.createbeyondlimits.block.rotaries.MechanicalRotaryUnionBlock;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

public class MechanicalRotaryUnionRenderer implements BlockEntityRenderer<MechanicalRotaryUnionBlockEntity> {

    public MechanicalRotaryUnionRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MechanicalRotaryUnionBlockEntity be, float partialTicks, PoseStack ms,
                       MultiBufferSource buffer, int light, int overlay) {

        Direction facing = be.getBlockState().getValue(MechanicalRotaryUnionBlock.FACING);

        // Render moving shafts
        renderSpinningShaft(ms, buffer, CBLPartialModels.ROTARY_UNION_SHAFT_V, be, false, 0, light, false);
        renderSpinningShaft(ms, buffer, CBLPartialModels.ROTARY_UNION_SHAFT_H, be, true, getRotationDegrees(facing), light, true);
    }

    private void renderSpinningShaft(PoseStack ms, MultiBufferSource buffer, PartialModel model,
                                     MechanicalRotaryUnionBlockEntity be, boolean horizontal, float yRot, int light, boolean reverse) {
        if (model == null) return;

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        float speed = be.getSpeed();
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = (time * speed * 3f / 10f) % 360;

        // Apply reversal if needed to sync with world rotation
        if (reverse) angle = -angle;

        if (horizontal) {
            ms.mulPose(Axis.YP.rotationDegrees(yRot));
            ms.mulPose(Axis.XP.rotationDegrees(angle));
        } else {
            ms.mulPose(Axis.YP.rotationDegrees(angle));
        }

        ms.translate(-0.5, -0.5, -0.5);

        CachedBuffers.partial(model, be.getBlockState())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        ms.popPose();
    }

    private float getRotationDegrees(Direction facing) {
        return switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }
}