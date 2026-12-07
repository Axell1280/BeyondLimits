package net.axell.createbeyondlimits.block.custom.thermal;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.block.custom.thermal.conductor.ThermalConductorBlock;
import net.axell.createbeyondlimits.client.particle.ThermalParticles;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.api.contraption.transformable.TransformableBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.decoration.encasing.EncasableBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchableWithBracket;
import com.simibubi.create.content.fluids.pipes.EncasedPipeBlock;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlockRotation;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.axell.createbeyondlimits.block.entity.thermal.ThermalPipeBlockEntity;
import net.createmod.catnip.data.Iterate;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;

public class ThermalPipeBlock extends PipeBlock implements SimpleWaterloggedBlock, IWrenchableWithBracket, EncasableBlock, TransformableBlock, IBE<ThermalPipeBlockEntity> {

    private static final VoxelShape OCCLUSION_BOX = Block.box(4, 4, 4, 12, 12, 12);

    public static final MapCodec<ThermalPipeBlock> CODEC = simpleCodec(ThermalPipeBlock::new);

    public ThermalPipeBlock(Properties properties) {
        super(4 / 16f, properties);
        this.registerDefaultState(super.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, false));
    }

    @Override
    public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
        var be = level.getBlockEntity(pos);
        if (be instanceof ThermalPipeBlockEntity pipeBe && pipeBe.hasFluid()) {
            return 4;
        }
        return 0;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        AdvancementBehaviour.setPlacedBy(level, pos, placer);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        ItemInteractionResult result = tryEncase(state, level, pos, stack, player, hand, hitResult);
        if (result.consumesAction())
            return result;

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public static boolean isThermalPipe(BlockState state) {
        return state.getBlock() instanceof ThermalPipeBlock;
    }

    public static boolean canConnectTo(BlockAndTintGetter level, BlockPos neighborPos, BlockState state, Direction dir) {
        if (state.getBlock() instanceof ThermalPipeBlock) {
            return true;
        }

        // Connects to back output port of the Siphon Drain
        if (state.is(ModBlocks.THERMAL_SIPHON_DRAIN.get())) {
            Direction drainFacing = state.getValue(ThermalSiphonDrainBlock.FACING);
            return dir == drainFacing;
        }

        // Connects to back input port of the Outflow
        if (state.is(ModBlocks.THERMAL_OUTFLOW.get())) {
            Direction outflowFacing = state.getValue(ThermalOutflowBlock.FACING);
            return dir == outflowFacing;
        }

        // Conductor perpendicular side alignment
        if (state.is(ModBlocks.THERMAL_CONDUCTOR.get())) {
            Direction conductorFacing = state.getValue(ThermalConductorBlock.FACING);
            boolean isNorthSouthFacing = (conductorFacing == Direction.NORTH || conductorFacing == Direction.SOUTH);

            if (isNorthSouthFacing) {
                return dir == Direction.EAST || dir == Direction.WEST;
            } else {
                return dir == Direction.NORTH || dir == Direction.SOUTH;
            }
        }

        return false;
    }


    public static boolean shouldDrawRim(BlockAndTintGetter world, BlockPos pos, BlockState state, Direction direction) {
        BlockPos offsetPos = pos.relative(direction);
        BlockState facingState = world.getBlockState(offsetPos);
        if (facingState.getBlock() instanceof EncasedPipeBlock)
            return true;
        if (!isThermalPipe(facingState))
            return true;
        return !canConnectTo(world, offsetPos, facingState, direction);
    }

    public static boolean shouldDrawCasing(BlockAndTintGetter world, BlockPos pos, BlockState state) {
        if (!isThermalPipe(state))
            return false;
        int connections = 0;
        for (Direction direction : Iterate.directions) {
            if (isOpenAt(state, direction))
                connections++;
        }
        // Casing is only drawn on 3+ way junctions (T-pipes, 4-ways, etc.)
        return connections > 2;
    }

    public static boolean isOpenAt(BlockState state, Direction direction) {
        return state.getValue(PROPERTY_BY_DIRECTION.get(direction));
    }

    @Nullable
    public static Axis getStraightPipeAxis(BlockState state) {
        if (!isThermalPipe(state))
            return null;
        Axis pipeAxis = null;
        for (Axis axis : Iterate.axes) {
            boolean axisOpen = true;
            for (Direction direction : Iterate.directions) {
                if (direction.getAxis() == axis)
                    continue;
                if (isOpenAt(state, direction))
                    axisOpen = false;
            }
            if (!axisOpen)
                continue;
            if (pipeAxis != null)
                return null;
            pipeAxis = axis;
        }
        return pipeAxis;
    }

    @Override
    protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN, BlockStateProperties.WATERLOGGED);
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return updateBlockState(defaultBlockState(), context.getNearestLookingDirection(), null, context.getLevel(), context.getClickedPos())
                .setValue(BlockStateProperties.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(BlockStateProperties.WATERLOGGED))
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));

        BlockState newState = updateBlockState(state, direction, direction.getOpposite(), world, pos);

        // Force model data invalidation on client side when neighbors update connection states
        if (world.isClientSide() && world.getBlockEntity(pos) instanceof ThermalPipeBlockEntity be) {
            be.requestModelDataUpdate();
        }

        return newState;
    }

    public BlockState updateBlockState(BlockState state, Direction preferredDirection, @Nullable Direction ignore, BlockAndTintGetter world, BlockPos pos) {
        BracketedBlockEntityBehaviour bracket = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
        if (bracket != null && bracket.isBracketPresent())
            return state;

        BlockState prevState = state;
        int prevStateSides = (int) Arrays.stream(Iterate.directions)
                .map(PROPERTY_BY_DIRECTION::get)
                .filter(prevState::getValue)
                .count();

        for (Direction d : Iterate.directions) {
            if (d != ignore) {
                boolean shouldConnect = canConnectTo(world, pos.relative(d), world.getBlockState(pos.relative(d)), d);
                state = state.setValue(PROPERTY_BY_DIRECTION.get(d), shouldConnect);
            }
        }

        Direction connectedDirection = null;
        for (Direction d : Iterate.directions) {
            if (isOpenAt(state, d)) {
                if (connectedDirection != null)
                    return state;
                connectedDirection = d;
            }
        }

        if (connectedDirection != null)
            return state.setValue(PROPERTY_BY_DIRECTION.get(connectedDirection.getOpposite()), true);

        if (prevStateSides == 2)
            return prevState;

        return state.setValue(PROPERTY_BY_DIRECTION.get(preferredDirection), true)
                .setValue(PROPERTY_BY_DIRECTION.get(preferredDirection.getOpposite()), true);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state != newState && !isMoving) {
            removeBracket(world, pos, true).ifPresent(stack -> Block.popResource(world, pos, stack));

            // Instant Network Invalidation Trigger
            if (!world.isClientSide()) {
                for (Direction dir : Direction.values()) {
                    world.blockUpdated(pos.relative(dir), world.getBlockState(pos.relative(dir)).getBlock());
                }
            }
        }
        if (state.hasBlockEntity() && (state.getBlock() != newState.getBlock() || !newState.hasBlockEntity())) {
            world.removeBlockEntity(pos);
        }
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    public Optional<ItemStack> removeBracket(BlockGetter world, BlockPos pos, boolean inOnReplacedContext) {
        BracketedBlockEntityBehaviour behaviour = BlockEntityBehaviour.get(world, pos, BracketedBlockEntityBehaviour.TYPE);
        if (behaviour == null)
            return Optional.empty();
        BlockState bracket = behaviour.removeBracket(inOnReplacedContext);
        if (bracket == null)
            return Optional.empty();
        return Optional.of(new ItemStack(bracket.getBlock()));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return false;
    }

    @Override
    public boolean supportsExternalFaceHiding(BlockState state) {
        return false;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return OCCLUSION_BOX;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return FluidPipeBlockRotation.rotate(state, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return FluidPipeBlockRotation.mirror(state, mirror);
    }

    @Override
    public BlockState transform(BlockState state, StructureTransform transform) {
        return FluidPipeBlockRotation.transform(state, transform);
    }

    @Override
    protected @NotNull MapCodec<? extends PipeBlock> codec() {
        return CODEC;
    }

    @Override
    public Class<ThermalPipeBlockEntity> getBlockEntityClass() {
        return ThermalPipeBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ThermalPipeBlockEntity> getBlockEntityType() {
        return ModBlockEntities.THERMAL_PIPE_BE.get();
    }

    @Nullable
    @Override
    public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return (lvl, pos, st, be) -> {
            if (be instanceof ThermalPipeBlockEntity pipeBe) {
                if (lvl.isClientSide() && pipeBe.hasFluid() && lvl.getGameTime() % 10 == 0) {
                    double px = pos.getX() + 0.5;
                    double py = pos.getY() + 0.5;
                    double pz = pos.getZ() + 0.5;

                    // Spawn flow particles drifting toward each open direction
                    for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
                        if (isOpenAt(st, dir)) {
                            ThermalParticles.spawnFlow(
                                    lvl, px, py, pz,
                                    (float) dir.getStepX(), (float) dir.getStepY(), (float) dir.getStepZ()
                            );
                        }
                    }
                }
            }
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flagIn) {
        if (Screen.hasShiftDown()) {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Summary").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".summary"))
                    .withStyle(ChatFormatting.DARK_GRAY));

            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Usage & Behavior").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_1"))
                    .withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.literal(" ")
                    .append(Component.translatable(this.getDescriptionId() + ".usage_2"))
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.empty());
            tooltip.add(Component.literal("Hold ")
                    .withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.literal("[Shift]").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" for Summary").withStyle(ChatFormatting.DARK_GRAY)));
        }

        super.appendHoverText(stack, context, tooltip, flagIn);
    }
}