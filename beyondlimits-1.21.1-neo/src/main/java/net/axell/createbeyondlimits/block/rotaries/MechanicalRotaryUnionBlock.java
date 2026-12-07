package net.axell.createbeyondlimits.block.rotaries;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.pipes.IAxisPipe;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.entity.MechanicalRotaryUnionBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class MechanicalRotaryUnionBlock extends DirectionalKineticBlock
        implements IBE<MechanicalRotaryUnionBlockEntity>, IAxisPipe {

    public static final MapCodec<MechanicalRotaryUnionBlock> CODEC = simpleCodec(MechanicalRotaryUnionBlock::new);

    public MechanicalRotaryUnionBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public net.minecraft.world.InteractionResult onWrenched(BlockState state, net.minecraft.world.item.context.UseOnContext context) {
        // Locks the wrench to ONLY cycle horizontally. Prevents UP/DOWN states entirely.
        Direction currentFacing = state.getValue(FACING);
        Direction newFacing = currentFacing.getClockWise();

        if (newFacing.getAxis() == Direction.Axis.Y) {
            newFacing = Direction.NORTH;
        }

        Level level = context.getLevel();
        if (!level.isClientSide) {
            level.setBlockAndUpdate(context.getClickedPos(), state.setValue(FACING, newFacing));
        }
        return net.minecraft.world.InteractionResult.SUCCESS;
    }

    @Override
    public Direction.Axis getAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        Direction facing = state.getValue(FACING);
        if (face == Direction.DOWN) return true;
        if (face == Direction.UP) return true;

        return switch (facing) {
            case NORTH -> face == Direction.EAST || face == Direction.WEST;
            case EAST  -> face == Direction.SOUTH || face == Direction.NORTH;
            case SOUTH -> face == Direction.WEST || face == Direction.EAST;
            case WEST  -> face == Direction.NORTH || face == Direction.SOUTH;
            default    -> false;
        };
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, world, pos, block, fromPos, isMoving);
        if (!world.isClientSide) {
            FluidPropagator.propagateChangedPipe(world, pos, state);
        }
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
    public Class<MechanicalRotaryUnionBlockEntity> getBlockEntityClass() {
        return MechanicalRotaryUnionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalRotaryUnionBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ROTARY_UNION.get();
    }
}