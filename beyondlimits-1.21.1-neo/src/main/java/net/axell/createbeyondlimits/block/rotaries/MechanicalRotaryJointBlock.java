package net.axell.createbeyondlimits.block.rotaries;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.block.IBE;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.entity.MechanicalRotaryJointBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;


import java.util.List;

public class MechanicalRotaryJointBlock extends KineticBlock
        implements IBE<MechanicalRotaryJointBlockEntity>, ICogWheel, IAxisPipe {

    public static final MapCodec<MechanicalRotaryJointBlock> CODEC =
            simpleCodec(MechanicalRotaryJointBlock::new);

    public MechanicalRotaryJointBlock(Properties properties) {
        super(properties);
    }

    // 🟢 Required by IAxisPipe helper methods
    @Override
    public Direction.Axis getAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    protected MapCodec<? extends KineticBlock> codec() {
        return CODEC;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, world, pos, oldState, movedByPiston);
        if (!world.isClientSide) {
            FluidPropagator.propagateChangedPipe(world, pos, state);
        }
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, net.minecraft.world.level.block.Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, world, pos, block, fromPos, isMoving);
        if (!world.isClientSide) {
            FluidPropagator.propagateChangedPipe(world, pos, state);
        }
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState blockState, Level level, BlockPos pos) {
        // Safe, clean way to handle redstone outputs in 1.21.1 without using FluidPropagator methods
        if (level.getBlockEntity(pos) instanceof MechanicalRotaryJointBlockEntity joint) {
            float speed = Math.abs(joint.getSpeed());
            if (speed == 0) return 0;
            // Safely maps kinetic speed (0-256) into a standard redstone strength (1-15)
            return Math.min(15, net.minecraft.util.Mth.floor(speed / 17f) + 1);
        }
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            // Summary Section
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Summary").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".summary"))
                    .withStyle(ChatFormatting.DARK_GRAY));

            // Usage Section
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Usage & Behavior").withStyle(ChatFormatting.GRAY));

            // Usage 1 (Kinetic)
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_1"))
                    .withStyle(ChatFormatting.DARK_GRAY));

            // Usage 2 (Fluid)
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_2"))
                    .withStyle(ChatFormatting.DARK_GRAY));

        } else {
            // Shift Prompt
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Hold ")
                    .withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal("[Shift]").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" for Summary").withStyle(ChatFormatting.DARK_GRAY)));
        }

        super.appendHoverText(stack, context, tooltip, flagIn);
    }

    @Override
    public Class<MechanicalRotaryJointBlockEntity> getBlockEntityClass() {
        return MechanicalRotaryJointBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalRotaryJointBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ROTARY_JOINT.get();
    }

    @Override
    public MechanicalRotaryJointBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.ROTARY_JOINT.get().create(pos, state);
    }
}
