# BLOCKS - All Block Related Classes

## Registry

### ModBlocks.java
`src/main/java/net/axell/createbeyondlimits/block/ModBlocks.java`
```java
package net.axell.createbeyondlimits.block;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.custom.*;
import net.axell.createbeyondlimits.block.rotaries.MechanicalRotaryJointBlock;
import net.axell.createbeyondlimits.block.rotaries.MechanicalRotaryUnionBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(BeyondLimits.MODID);

    public static final Supplier<Block> AROMA_DISPERSER_BLOCK = BLOCKS.register("aroma_disperser",
            () -> new AromaDisperserBlock(
                    BlockBehaviour.Properties.of()
                            .requiresCorrectToolForDrops()
                            .strength(1.5f, 2f)
                            .mapColor(MapColor.COLOR_YELLOW)
                            .noOcclusion()
                            .sound(SoundType.METAL)
                            .lightLevel(state -> 10)
            ));

    public static final Supplier<Block> SPRINKLER_BLOCK = BLOCKS.register("sprinkler",
            () -> new SprinklerBlock(BlockBehaviour.Properties.of()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)
                    .strength(1.5f, 2f)
                    .lightLevel(state -> 4 )
                    .noOcclusion()));


    public static final Supplier<Block> ROTARY_JOINT = BLOCKS.register("rotary_joint",
            () -> new MechanicalRotaryJointBlock(BlockBehaviour.Properties.of()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.WOOD)
                    .strength(1f, 1.5f)
                    .noOcclusion()));

    public static final Supplier<Block> ROTARY_UNION = BLOCKS.register("rotary_union",
            () -> new MechanicalRotaryUnionBlock(BlockBehaviour.Properties.of()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.WOOD)
                    .strength(1f, 1.5f)
                    .noOcclusion()));

    // --- OTHER BLOCKS ---

    public static final Supplier<Block> BLUE_CHEESE_BLOCK = BLOCKS.register("blue_cheese_block",
            () -> new CheeseBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.5f)
                            .sound(SoundType.WOOL)
                            .mapColor(MapColor.COLOR_BLUE),
                    CheeseType.BLUE
            ));

    public static final Supplier<Block> CHEESE_BLOCK = BLOCKS.register("cheese_block",
            () -> new CheeseBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.5f)
                            .sound(SoundType.WOOL)
                            .mapColor(MapColor.COLOR_ORANGE),
                    CheeseType.NORMAL
            ));

    public static final Supplier<Block> PARMESAN_CHEESE_BLOCK = BLOCKS.register("parmesan_cheese_block",
            () -> new CheeseBlock(
                    BlockBehaviour.Properties.of()
                            .strength(0.5f)
                            .sound(SoundType.WOOL)
                            .mapColor(MapColor.COLOR_YELLOW),
                    CheeseType.PARMESAN
            ));

    public static final Supplier<Block> DOMESTIC_SUNFLOWER = BLOCKS.register("domestic_sunflower",
            () -> new DomesticatedSunflowerBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)
                            .noOcclusion()
                            .sound(SoundType.CROP)
            ));



    public static final Supplier<Block> PHOSPHATE_ORE = BLOCKS.register("phosphate_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(2, 4),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
                            .strength(2.0f)
                            .sound(SoundType.STONE)
                            .requiresCorrectToolForDrops()
            ));

    public static final Supplier<Block> DEEPSLATE_PHOSPHATE_ORE = BLOCKS.register("deepslate_phosphate_ore",
            () -> new DropExperienceBlock(
                    UniformInt.of(4, 8),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE)
                            .strength(3.0f)
                            .sound(SoundType.DEEPSLATE)
                            .requiresCorrectToolForDrops()
            ));

    public static final Supplier<Block> ANCHOR = BLOCKS.register("anchor",
            () -> new AnchorBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_GRAY)
                            .strength(1.5f, 3.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .sound(SoundType.ANVIL)
            ));

    public static final Supplier<Block> BASE_FRAGRANCE = BLOCKS.register("fragrance",
            () -> new FragranceBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_GRAY)
                            .strength(1.5f, 3.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .sound(SoundType.ANVIL)
            ));

    public static final Supplier<Block> FRAGRANCE_CINDER = BLOCKS.register("fragrance_cinder",
            () -> new CinderFragranceBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .strength(3.0f, 6.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .lightLevel(state -> 8)
                            .sound(SoundType.NETHERITE_BLOCK)
            ));

    public static final Supplier<Block> FRAGRANCE_MALICE = BLOCKS.register("fragrance_malice",
            () -> new MaliceFragranceBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .strength(3.0f, 6.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .lightLevel(state -> 8)
                            .sound(SoundType.NETHERITE_BLOCK)
            ));

    public static final Supplier<Block> FRAGRANCE_BASTION = BLOCKS.register("fragrance_bastion",
            () -> new BastionFragranceBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.NETHER)
                            .strength(3.0f, 6.0f)
                            .requiresCorrectToolForDrops()
                            .noOcclusion()
                            .lightLevel(state -> 8)
                            .sound(SoundType.NETHERITE_BLOCK)
            ));

    public static final Supplier<Block> INTENSIFIED_ANCHOR = BLOCKS.register("intensified_anchor",
            () -> new IntensifiedAnchorBlock(
                    BlockBehaviour.Properties.of()
                            .mapColor(MapColor.COLOR_PURPLE)
                            .strength(1000.0f, 12.0f)
                            .noOcclusion()
                            .dynamicShape()
                            .isValidSpawn((state, getter, pos, type) -> false)
                            .lightLevel(state -> 15)
                            .sound(SoundType.NETHERITE_BLOCK)
            ));

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
```

### ModBlockEntities.java
`src/main/java/net/axell/createbeyondlimits/block/ModBlockEntities.java`
```java
package net.axell.createbeyondlimits.block;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.entity.*;

import net.minecraft.world.level.block.entity.BlockEntityType;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    BeyondLimits.MODID);

    public static final Supplier<BlockEntityType<AromaDisperserBlockEntity>> AROMA_DISPERSER =
            BLOCK_ENTITIES.register("aroma_disperser", () ->
                    BlockEntityType.Builder.of(
                            AromaDisperserBlockEntity::new,
                            ModBlocks.AROMA_DISPERSER_BLOCK.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<SprinklerBlockEntity>> SPRINKLER =
            BLOCK_ENTITIES.register("sprinkler", () ->
                    BlockEntityType.Builder.of(SprinklerBlockEntity::new, ModBlocks.SPRINKLER_BLOCK.get())
                            .build(null));

    public static final Supplier<BlockEntityType<MechanicalRotaryJointBlockEntity>> ROTARY_JOINT =
            BLOCK_ENTITIES.register("rotary_joint", () ->
                    BlockEntityType.Builder.of(MechanicalRotaryJointBlockEntity::new, ModBlocks.ROTARY_JOINT.get())
                            .build(null));

    public static final Supplier<BlockEntityType<MechanicalRotaryUnionBlockEntity>> ROTARY_UNION =
            BLOCK_ENTITIES.register("rotary_union", () ->
                    BlockEntityType.Builder.of(
                            MechanicalRotaryUnionBlockEntity::new,
                            ModBlocks.ROTARY_UNION.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<MaliceFragranceBlockEntity>> MALICE_FRAGRANCE =
            BLOCK_ENTITIES.register("malice_fragrance", () ->
                    BlockEntityType.Builder.of(
                            MaliceFragranceBlockEntity::new,
                            ModBlocks.FRAGRANCE_MALICE.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<CinderFragranceBlockEntity>> CINDER_FRAGRANCE =
            BLOCK_ENTITIES.register("cinder_fragrance", () ->
                    BlockEntityType.Builder.of(
                            CinderFragranceBlockEntity::new,
                            ModBlocks.FRAGRANCE_CINDER.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<BastionFragranceBlockEntity>> BASTION_FRAGRANCE =
            BLOCK_ENTITIES.register("bastion_fragrance", () ->
                    BlockEntityType.Builder.of(
                            BastionFragranceBlockEntity::new,
                            ModBlocks.FRAGRANCE_BASTION.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<IntensifiedAnchorBlockEntity>> INTENSIFIED_ANCHOR =
            BLOCK_ENTITIES.register("intensified_anchor", () ->
                    BlockEntityType.Builder.of(
                            IntensifiedAnchorBlockEntity::new,
                            ModBlocks.INTENSIFIED_ANCHOR.get()
                    ).build(null)
            );

    public static final Supplier<BlockEntityType<AnchorBlockEntity>> ANCHOR_BE =
            BLOCK_ENTITIES.register("anchor_be", () ->
                    BlockEntityType.Builder.of(
                            AnchorBlockEntity::new,
                            ModBlocks.ANCHOR.get()
                    ).build(null)
            );

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
```

## Custom Blocks

### AnchorBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/AnchorBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.entity.AnchorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

public class AnchorBlock extends BaseEntityBlock {

    public static final VoxelShape SHAPE =
            box(2.0D, 0.0D, 2.0D, 14.0D, 12.0D, 14.0D);

    // REQUIRED IN 1.21+
    public static final MapCodec<AnchorBlock> CODEC =
            simpleCodec(AnchorBlock::new);

    public AnchorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected boolean propagatesSkylightDown(
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof AnchorBlockEntity anchorBE) {
                anchorBE.startRitual(player);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnchorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level,
            BlockState state,
            BlockEntityType<T> type
    ) {
        return createTickerHelper(
                type,
                ModBlockEntities.ANCHOR_BE.get(),
                AnchorBlockEntity::tick
        );
    }
}
```

### AromaDisperserBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/AromaDisperserBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.axell.createbeyondlimits.block.entity.AromaDisperserBlockEntity;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;

public class AromaDisperserBlock extends HorizontalKineticBlock implements IBE<AromaDisperserBlockEntity> {

    public static final MapCodec<AromaDisperserBlock> CODEC = simpleCodec(AromaDisperserBlock::new);

    public AromaDisperserBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalKineticBlock> codec() {
        return CODEC;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.DOWN;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    // 1. Handling Item Insertion (Putting Potion in)
    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack heldItem,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AromaDisperserBlockEntity disperser) {
            double hitX = hit.getLocation().x - pos.getX();
            int targetSlot = (hitX < 0.5) ? 0 : 1;
            ItemStack currentStored = disperser.inventory.getStackInSlot(targetSlot);

            if (heldItem.getItem() instanceof PotionItem && currentStored.isEmpty()) {
                disperser.inventory.setStackInSlot(targetSlot, heldItem.split(1));
                disperser.notifyUpdate();
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    // 2. FIXED FOR CREATE HIERARCHY: Swapped to InteractionResult to match HorizontalKineticBlock
    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hit
    ) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AromaDisperserBlockEntity disperser) {
            double hitX = hit.getLocation().x - pos.getX();
            int targetSlot = (hitX < 0.5) ? 0 : 1;
            ItemStack currentStored = disperser.inventory.getStackInSlot(targetSlot);

            if (!currentStored.isEmpty()) {
                if (!player.getInventory().add(currentStored.copy())) {
                    player.drop(currentStored.copy(), false);
                }
                disperser.inventory.setStackInSlot(targetSlot, ItemStack.EMPTY);
                disperser.notifyUpdate();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public Class<AromaDisperserBlockEntity> getBlockEntityClass() {
        return AromaDisperserBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends AromaDisperserBlockEntity> getBlockEntityType() {
        return ModBlockEntities.AROMA_DISPERSER.get();
    }
}
```

### BastionFragranceBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/BastionFragranceBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.axell.createbeyondlimits.world.SoulLinkData;
import org.jetbrains.annotations.Nullable;

public class BastionFragranceBlock extends BaseEntityBlock {
    public static final MapCodec<BastionFragranceBlock> CODEC = simpleCodec(BastionFragranceBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private final String myType = "bastion";

    public BastionFragranceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            // Your custom check layout goes here (e.g., displaying bounded player text data)
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            SoulLinkData.get(serverLevel).removeLinkAt(pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level instanceof ServerLevel serverLevel) {
            if (level.dimension() != Level.NETHER) {
                level.destroyBlock(pos, true);
                return;
            }
            SoulLinkData data = SoulLinkData.get(serverLevel);
            if (!data.isPlayerBoundToType(player.getUUID(), myType)) {
                data.addLink(player.getUUID(), myType, pos);
                // Hook your binding update logic safely here
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null; // Return your specific BlockEntity if needed
    }
}
```

### CheeseBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/CheeseBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CheeseBlock extends CakeBlock {
    // 1.21.1 Codec Handling for a Block with custom parameter parameters
    public static final MapCodec<CheeseBlock> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    propertiesCodec(),
                    com.mojang.serialization.Codec.STRING.xmap(
                            name -> java.util.Arrays.stream(CheeseType.values()).filter(t -> t.getName().equals(name)).findFirst().orElse(CheeseType.NORMAL),
                            CheeseType::getName
                    ).fieldOf("cheese_type").forGetter(block -> block.cheeseType)
            ).apply(instance, CheeseBlock::new)
    );

    private final CheeseType cheeseType;

    protected static final VoxelShape[] SHAPE_BY_BITE = new VoxelShape[]{
            Block.box(1.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),  // 0 Bites
            Block.box(3.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),  // 1 Bite
            Block.box(5.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),  // 2 Bites
            Block.box(7.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),  // 3 Bites
            Block.box(9.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D),  // 4 Bites
            Block.box(11.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D), // 5 Bites
            Block.box(13.0D, 0.0D, 1.0D, 15.0D, 9.0D, 15.0D)  // 6 Bites
    };

    public CheeseBlock(Properties properties, CheeseType cheeseType) {
        super(properties);
        this.cheeseType = cheeseType;
        this.registerDefaultState(this.stateDefinition.any().setValue(BITES, 0));
    }

    // Fixed covariant return type signature to resolve CakeBlock definition clash
    @Override
    public MapCodec<CakeBlock> codec() {
        return (MapCodec<CakeBlock>) (Object) CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_BITE[state.getValue(BITES)];
    }

    // Modernized activation endpoint mapping
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.canEat(false)) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            if (eatCheese(level, pos, state, player).consumesAction()) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.CONSUME;
        }

        return eatCheese(level, pos, state, player);
    }

    protected InteractionResult eatCheese(Level level, BlockPos pos, BlockState state, Player player) {
        level.playSound(null, pos, SoundEvents.GENERIC_EAT, SoundSource.BLOCKS, 0.25f, 1.0f);

        player.getFoodData().eat(2, 0.1F);
        applyCheeseEffects(player, cheeseType);

        int bites = state.getValue(BITES);
        if (bites < 6) {
            level.setBlock(pos, state.setValue(BITES, bites + 1), 3);
        } else {
            level.removeBlock(pos, false);
        }

        return InteractionResult.SUCCESS;
    }

    private void applyCheeseEffects(Player player, CheeseType type) {
        player.addEffect(new MobEffectInstance(MobEffects.SATURATION, 200, type.getSaturationLevel() - 1, false, true));

        if (type.getResistanceLevel() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, type.getResistanceLevel() - 1, false, true));
        }
    }
}
```

### CheeseType.java
`src/main/java/net/axell/createbeyondlimits/block/custom/CheeseType.java`
```java
package net.axell.createbeyondlimits.block.custom;

public enum CheeseType {
    BLUE("blue_cheese", 1, 1),
    NORMAL("cheese", 1, 0),
    PARMESAN("parmesan_cheese", 2, 2);

    private final String name;
    private final int saturationLevel;
    private final int resistanceLevel;

    CheeseType(String name, int saturationLevel, int resistanceLevel) {
        this.name = name;
        this.saturationLevel = saturationLevel;
        this.resistanceLevel = resistanceLevel;
    }

    public String getName() {
        return name;
    }

    public int getSaturationLevel() {
        return saturationLevel;
    }

    public int getResistanceLevel() {
        return resistanceLevel;
    }
}
```

### CinderFragranceBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/CinderFragranceBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.axell.createbeyondlimits.world.SoulLinkData;
import org.jetbrains.annotations.Nullable;

public class CinderFragranceBlock extends BaseEntityBlock {
    public static final MapCodec<CinderFragranceBlock> CODEC = simpleCodec(CinderFragranceBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private final String myType = "cinder";

    public CinderFragranceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            // Nether dimension sync feedback loops
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            SoulLinkData.get(serverLevel).removeLinkAt(pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level instanceof ServerLevel serverLevel) {
            if (level.dimension() != Level.NETHER) {
                level.destroyBlock(pos, true);
                return;
            }
            SoulLinkData data = SoulLinkData.get(serverLevel);
            if (!data.isPlayerBoundToType(player.getUUID(), myType)) {
                data.addLink(player.getUUID(), myType, pos);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
```

### DomesticatedSunflowerBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/DomesticatedSunflowerBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import net.axell.createbeyondlimits.item.Moditems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class DomesticatedSunflowerBlock extends CropBlock {
    // 1.21.1 Serialization Codec Requirement
    public static final MapCodec<DomesticatedSunflowerBlock> CODEC = simpleCodec(DomesticatedSunflowerBlock::new);

    public DomesticatedSunflowerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    public int getMaxAge() {
        return 3;
    }

    @Override
    protected IntegerProperty getAgeProperty() {
        return BlockStateProperties.AGE_3;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(getAgeProperty());
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(Blocks.COARSE_DIRT) || state.is(Blocks.FARMLAND);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        if (!level.canSeeSky(above)) {
            return false;
        }
        if (!level.getBlockState(above).isAir()) {
            return false;
        }
        // Fixed 1.21.1 Light Tracking pipeline syntax
        return level.getBrightness(LightLayer.SKY, above) >= 9
                && super.canSurvive(state, level, pos);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return Moditems.SUNFLOWER_SEEDS.get();
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(Moditems.SUNFLOWER_SEEDS.get());
    }
}
```

### FragranceBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/FragranceBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;


public class FragranceBlock extends Block {

    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);

    public FragranceBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    public RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return true;
    }
}
```

### IntensifiedAnchorBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/IntensifiedAnchorBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllItems;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.world.SoulLinkData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import net.minecraft.server.level.ServerPlayer;
import net.axell.createbeyondlimits.advancement.ModCriteria;

import java.util.UUID;

public class IntensifiedAnchorBlock extends BaseEntityBlock {
    // 1.21.1 Static Serialization Codec
    public static final MapCodec<IntensifiedAnchorBlock> CODEC = simpleCodec(IntensifiedAnchorBlock::new);

    public static final VoxelShape SHAPE = Block.box(0.0D, 0.0D, 0.0D, 14.0D, 21.0D, 14.0D);
    private final String myType = "anchor";

    public IntensifiedAnchorBlock(Properties pProperties) {
        super(pProperties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState pState) {
        return RenderShape.MODEL;
    }

    // Modernized 1.21.1 Empty-Hand/Interaction Endpoint
    @Override
    protected InteractionResult useWithoutItem(BlockState pState, Level pLevel, BlockPos pPos, Player pPlayer, BlockHitResult pHit) {
        if (!pLevel.isClientSide && pLevel instanceof ServerLevel serverLevel) {
            SoulLinkData data = SoulLinkData.get(serverLevel);
            UUID uuid = pPlayer.getUUID();

            if (data.isPlayerBoundToType(uuid, myType) && !pPos.equals(data.getBoundPosForType(uuid, myType))) {
                pPlayer.displayClientMessage(Component.literal("Your soul is already anchored elsewhere!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
                pPlayer.hurt(pLevel.damageSources().magic(), 6.0f);
                return InteractionResult.FAIL;
            }

            if (pPlayer.getMainHandItem().is(AllItems.WRENCH.get()) && data.isPlayerBoundToType(uuid, myType)) {
                pPlayer.displayClientMessage(Component.literal("The Anchor is locked to this coordinate.").withStyle(ChatFormatting.DARK_PURPLE), true);
                return InteractionResult.FAIL;
            }

            if (!data.isPlayerBoundToType(uuid, myType)) {
                data.addLink(uuid, myType, pPos);
                updateBindingState(pLevel, pPos, pState, true);

                if (pPlayer instanceof ServerPlayer serverPlayer) {
                    ModCriteria.ANCHOR_CLAIMED.get().trigger(serverPlayer);
                }

                pPlayer.displayClientMessage(Component.literal("Soul have been ANCHORED.").withStyle(ChatFormatting.GOLD), false);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.sidedSuccess(pLevel.isClientSide);
    }

    private void updateBindingState(Level level, BlockPos pos, BlockState state, boolean bound) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            be.getPersistentData().putBoolean("SoulBound", bound);
            be.setChanged();
            level.sendBlockUpdated(pos, state, state, 3);
        }
    }

    @Override
    public void onRemove(BlockState pState, Level pLevel, BlockPos pPos, BlockState pNewState, boolean pIsMoving) {
        if (!pLevel.isClientSide && !pState.is(pNewState.getBlock()) && pLevel instanceof ServerLevel serverLevel) {
            SoulLinkData.get(serverLevel).removeLinkAt(pPos);
            super.onRemove(pState, pLevel, pPos, pNewState, pIsMoving);
        }
    }

    @Override
    public void setPlacedBy(Level pLevel, BlockPos pPos, BlockState pState, @Nullable LivingEntity pPlacer, ItemStack pStack) {
        if (!pLevel.isClientSide && pPlacer instanceof Player player && pLevel instanceof ServerLevel serverLevel) {
            if (pLevel.dimension() != Level.NETHER) {
                pLevel.destroyBlock(pPos, true);
                return;
            }
            SoulLinkData data = SoulLinkData.get(serverLevel);
            if (!data.isPlayerBoundToType(player.getUUID(), myType)) {
                data.addLink(player.getUUID(), myType, pPos);
                updateBindingState(pLevel, pPos, pState, true);

                if (player instanceof ServerPlayer serverPlayer) {
                    ModCriteria.ANCHOR_CLAIMED.get().trigger(serverPlayer);
                }
            }
        }
    }

    @Override
    public float getDestroyProgress(BlockState pState, Player pPlayer, BlockGetter pLevel, BlockPos pPos) {
        BlockEntity be = pLevel.getBlockEntity(pPos);
        if (be != null && be.getPersistentData().getBoolean("SoulBound")) {
            return 0.0F;
        }
        return super.getDestroyProgress(pState, pPlayer, pLevel, pPos);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null && be.getPersistentData().getBoolean("SoulBound")) {
            return 3600000.0F;
        }
        return super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return true;
    }

    @Override
    protected float getShadeBrightness(BlockState pState, BlockGetter pLevel, BlockPos pPos) {
        return 1.0f;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pPos, BlockState pState) {
        return ModBlockEntities.INTENSIFIED_ANCHOR.get().create(pPos, pState);
    }
}
```

### MaliceFragranceBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/MaliceFragranceBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.axell.createbeyondlimits.world.SoulLinkData;
import org.jetbrains.annotations.Nullable;

public class MaliceFragranceBlock extends BaseEntityBlock {
    public static final MapCodec<MaliceFragranceBlock> CODEC = simpleCodec(MaliceFragranceBlock::new);
    public static final VoxelShape SHAPE = Block.box(2.0D, 0.0D, 2.0D, 14.0D, 10.0D, 14.0D);
    private final String myType = "malice";

    public MaliceFragranceBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            // Tooltip or binding messaging actions
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            SoulLinkData.get(serverLevel).removeLinkAt(pos);
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof Player player && level instanceof ServerLevel serverLevel) {
            if (level.dimension() != Level.NETHER) {
                level.destroyBlock(pos, true);
                return;
            }
            SoulLinkData data = SoulLinkData.get(serverLevel);
            if (!data.isPlayerBoundToType(player.getUUID(), myType)) {
                data.addLink(player.getUUID(), myType, pos);
            }
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }
}
```

### SprinklerBlock.java
`src/main/java/net/axell/createbeyondlimits/block/custom/SprinklerBlock.java`
```java
package net.axell.createbeyondlimits.block.custom;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.entity.SprinklerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SprinklerBlock extends KineticBlock implements IBE<SprinklerBlockEntity> {

    public static final MapCodec<SprinklerBlock> CODEC = simpleCodec(SprinklerBlock::new);

    public SprinklerBlock(Properties properties) {
        super(properties);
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
        return face == Direction.DOWN;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public Class<SprinklerBlockEntity> getBlockEntityClass() {
        return SprinklerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SprinklerBlockEntity> getBlockEntityType() {
        return ModBlockEntities.SPRINKLER.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return ModBlockEntities.SPRINKLER.get().create(pos, state);
    }
}
```

## Block Entities

### AnchorBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/AnchorBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.config.ModConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.axell.createbeyondlimits.advancement.ModCriteria;

public class AnchorBlockEntity extends BlockEntity {

    private int ritualTimer = 0;
    private boolean isRitualActive = false;

    public AnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ANCHOR_BE.get(), pos, state);
    }

    public void startRitual(Player player) {
        if (isRitualSetupValid()) {
            isRitualActive = true;
            setChanged();

            if (player instanceof ServerPlayer serverPlayer) {
                ModCriteria.RITUAL_STARTED.get().trigger(serverPlayer);
            }

            player.displayClientMessage(
                    Component.literal("§bThe Anchor awakens... the air grows heavy."),
                    true
            );
        } else {
            player.displayClientMessage(
                    Component.literal("§cThe ritual setup is incomplete. Check the 3x3 fire and corners."),
                    true
            );
        }
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AnchorBlockEntity be) {
        if (level.isClientSide || !be.isRitualActive) return;

        be.ritualTimer++;

        int mult = ModConfigs.RITUAL_PARTICLE_MULTIPLIER.get();
        int totalTicks = ModConfigs.RITUAL_DURATION_TICKS.get();

        // Phase 1
        if (be.ritualTimer >= (totalTicks * 0.2)
                && be.ritualTimer <= (totalTicks * 0.4)
                && be.ritualTimer % 40 == 0) {
            be.consumeRitualCorners(level, pos, false);
        }

        // Phase 2
        if (be.ritualTimer >= (totalTicks * 0.6)
                && be.ritualTimer <= (totalTicks * 0.8)
                && be.ritualTimer % 100 == 0) {
            be.consumeRitualCorners(level, pos, true);
        }

        if (be.ritualTimer % 5 == 0) {
            be.spawnDomeParticles((ServerLevel) level, pos, mult);
            be.applyDomeRepulsion(level, pos);
        }

        if (be.ritualTimer % 10 == 0) {
            be.spawnSuckingParticles((ServerLevel) level, pos, mult);
        }

        if (be.ritualTimer % 1200 == 0) {
            level.explode(
                    null,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    3.0f,
                    Level.ExplosionInteraction.NONE
            );
        }

        if (be.ritualTimer >= totalTicks) {
            be.finishRitual(level, pos);
        }
    }


    private void consumeRitualCorners(Level level, BlockPos pos, boolean eatTop) {

        BlockPos[] corners = {
                pos.offset(-2, 0, -2),
                pos.offset(2, 0, -2),
                pos.offset(-2, 0, 2),
                pos.offset(2, 0, 2)
        };

        for (BlockPos p : corners) {

            if (eatTop && !level.getBlockState(p).isAir()) {
                consumeBlock(level, p);
                break;
            }

            if (!eatTop && !level.getBlockState(p.below()).isAir()) {
                consumeBlock(level, p.below());
                break;
            }
        }
    }

    private void consumeBlock(Level level, BlockPos target) {

        if (!level.getBlockState(target).isAir()) {

            level.setBlock(target, Blocks.AIR.defaultBlockState(), 3);

            if (level instanceof ServerLevel sl) {

                sl.sendParticles(
                        ParticleTypes.LARGE_SMOKE,
                        target.getX() + 0.5,
                        target.getY() + 0.5,
                        target.getZ() + 0.5,
                        10,
                        0.1,
                        0.1,
                        0.1,
                        0.05
                );

                sl.sendParticles(
                        ParticleTypes.SOUL_FIRE_FLAME,
                        target.getX() + 0.5,
                        target.getY() + 0.5,
                        target.getZ() + 0.5,
                        5,
                        0.1,
                        0.1,
                        0.1,
                        0.02
                );
            }
        }
    }

    // ---------------- PARTICLES ----------------

    private void spawnDomeParticles(ServerLevel level, BlockPos pos, int mult) {
        double radius = 4.5;

        for (int i = 0; i < 5 * mult; i++) {
            double u = level.random.nextDouble();
            double v = level.random.nextDouble();

            double theta = 2 * Math.PI * u;
            double phi = Math.acos(v);

            double x = radius * Math.cos(theta) * Math.sin(phi);
            double y = radius * Math.cos(phi);
            double z = radius * Math.sin(theta) * Math.sin(phi);

            if (y >= 0) {
                level.sendParticles(
                        ParticleTypes.SOUL,
                        pos.getX() + 0.5 + x,
                        pos.getY() + y,
                        pos.getZ() + 0.5 + z,
                        1, 0, 0, 0, 0
                );
            }
        }
    }

    private void applyDomeRepulsion(Level level, BlockPos pos) {
        double radius = 4.5;

        level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(radius))
                .forEach(entity -> {

                    double dx = entity.getX() - (pos.getX() + 0.5);
                    double dy = entity.getY() - pos.getY();
                    double dz = entity.getZ() - (pos.getZ() + 0.5);

                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

                    if (dist < radius && dist > 0.001) {
                        entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));

                        entity.setDeltaMovement(new Vec3(
                                (dx / dist) * 0.8,
                                0.3,
                                (dz / dist) * 0.8
                        ));
                        entity.hurtMarked = true;
                    }
                });
    }

    private void spawnSuckingParticles(ServerLevel level, BlockPos pos, int multiplier) {
        BlockPos[] corners = {
                pos.offset(-2, 0, -2),
                pos.offset(2, 0, -2),
                pos.offset(-2, 0, 2),
                pos.offset(2, 0, 2)
        };

        for (BlockPos corner : corners) {

            double dx = (pos.getX() + 0.5) - (corner.getX() + 0.5);
            double dz = (pos.getZ() + 0.5) - (corner.getZ() + 0.5);

            int count = 5 * multiplier;

            for (int i = 0; i < count; i++) {
                double step = i / (double) count;

                level.sendParticles(
                        ParticleTypes.SOUL,
                        corner.getX() + 0.5 + (dx * step),
                        pos.getY() + 0.5,
                        corner.getZ() + 0.5 + (dz * step),
                        1, 0, 0, 0, 0
                );
            }
        }
    }

    private void finishRitual(Level level, BlockPos pos) {

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {

                if (Math.sqrt(x * x + z * z) <= 2.8) {
                    level.setBlock(pos.offset(x, -1, z),
                            Blocks.BEDROCK.defaultBlockState(),
                            3);
                }
            }
        }

        level.players().forEach(player -> {
            if (player.distanceToSqr(pos.getCenter()) < 400) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 140, 0));
            }
        });

        level.setBlock(pos, ModBlocks.INTENSIFIED_ANCHOR.get().defaultBlockState(), 3);
    }

    // ---------------- VALIDATION ----------------

    private boolean isRitualSetupValid() {
        if (level == null) return false;

        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (x == 0 && z == 0) continue;

                if (!level.getBlockState(worldPosition.offset(x, 0, z))
                        .is(Blocks.SOUL_FIRE)) {
                    return false;
                }
            }
        }

        BlockPos[] corners = {
                worldPosition.offset(-2, 0, -2),
                worldPosition.offset(2, 0, -2),
                worldPosition.offset(-2, 0, 2),
                worldPosition.offset(2, 0, 2)
        };

        int active = 0;
        int empty = 0;
        Block firstType = null;

        for (BlockPos p : corners) {
            BlockState state = level.getBlockState(p);

            if (state.is(ModBlocks.BASE_FRAGRANCE.get())) {
                empty++;
            } else if (isFragrance(state)) {

                if (firstType != null && state.is(firstType)) return false;

                firstType = state.getBlock();
                active++;
            }
        }

        return active == 2 && empty == 2;
    }

    private boolean isFragrance(BlockState state) {
        return state.is(ModBlocks.FRAGRANCE_MALICE.get())
                || state.is(ModBlocks.FRAGRANCE_CINDER.get())
                || state.is(ModBlocks.FRAGRANCE_BASTION.get());
    }

    // ---------------- NBT (1.21+) ----------------

    @Override
    public void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ritualTimer = tag.getInt("timer");
        isRitualActive = tag.getBoolean("active");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("timer", ritualTimer);
        tag.putBoolean("active", isRitualActive);
    }
}
```

### AromaDisperserBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/AromaDisperserBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class AromaDisperserBlockEntity extends KineticBlockEntity {

    // 2-slot internal inventory handler for the filter squares
    public final ItemStackHandler inventory = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return stack.getItem() instanceof PotionItem;
        }

        @Override
        protected void onContentsChanged(int slot) {
            notifyUpdate(); // Crucial for alerting the 3D Item Renderer to update live
        }
    };

    public AromaDisperserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AROMA_DISPERSER.get(), pos, state);
    }

    public int getDispersalRange() {
        float speed = Math.abs(getSpeed());
        if (speed == 0) return 0;

        int calculatedRadius = 8 + Math.round(speed / 16f);
        return Math.min(calculatedRadius, 128);
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide || level.getGameTime() % 20 != 0) return;

        int range = getDispersalRange();
        if (range <= 0) return;

        AABB area = new AABB(worldPosition).inflate(range);
        List<LivingEntity> entitiesInRange = level.getEntitiesOfClass(LivingEntity.class, area);

        for (int i = 0; i < 2; i++) {
            ItemStack potionStack = inventory.getStackInSlot(i);
            if (potionStack.isEmpty()) continue;

            // FIX 1: PotionContents uses get(DataComponents.POTION_CONTENTS)
            PotionContents contents = potionStack.get(DataComponents.POTION_CONTENTS);
            if (contents == null) continue;

            // FIX 2: Swapped allEffects() to getAllEffects() to fix the method resolution error
            Iterable<MobEffectInstance> effects = contents.getAllEffects();

            for (LivingEntity entity : entitiesInRange) {
                for (MobEffectInstance effect : effects) {
                    Holder<MobEffect> effectHolder = effect.getEffect();

                    entity.addEffect(new MobEffectInstance(
                            effectHolder,
                            100, // 5 seconds
                            effect.getAmplifier(),
                            true,
                            true
                    ));
                }
            }
        }
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (compound.contains("Inventory")) {
            inventory.deserializeNBT(registries, compound.getCompound("Inventory"));
        }
    }

    public void notifyUpdate() {
        setChanged();
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public float calculateStressApplied() {
        float impact = 4.0f;
        this.lastStressApplied = impact;
        return impact;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        int currentRange = getDispersalRange();

        tooltip.add(Component.literal(""));
        tooltip.add(Component.literal("§bAroma Range: §f" + currentRange + " blocks"));

        return true;
    }
}
```

### BastionFragranceBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/BastionFragranceBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class BastionFragranceBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public BastionFragranceBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.BASTION_FRAGRANCE.get(), pPos, pBlockState);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.literal("§bFragrance: §eBastion")));
        if (this.getPersistentData().getBoolean("SoulBound")) {
            tooltip.add(Component.literal("§7Status: §aSoul Bound"));
            tooltip.add(Component.literal("§7Active Effects:"));
            tooltip.add(Component.literal(" §3- Speed II"));
            tooltip.add(Component.literal(" §2- Luck"));
            tooltip.add(Component.literal(" §6- Piglin Passivity"));
            tooltip.add(Component.literal(" §6- Weaker Brute Attacks"));
        } else {
            tooltip.add(Component.literal("§7Status: §6Unclaimed"));
        }
        return true;
    }

    // Modern 1.21.1 Registry-Aware Save Hooks
    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
    }

    // Modern 1.21.1 Network Packet Syncing
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
```

### CinderFragranceBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/CinderFragranceBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class CinderFragranceBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public CinderFragranceBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.CINDER_FRAGRANCE.get(), pPos, pBlockState);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.literal("§bFragrance: §6Cinder")));
        if (this.getPersistentData().getBoolean("SoulBound")) {
            tooltip.add(Component.literal("§7Status: §aSoul Bound"));
            tooltip.add(Component.literal("§7Active Effects:"));
            tooltip.add(Component.literal(" §6- Fire Resistance"));
            tooltip.add(Component.literal(" §e- Haste II"));
        } else {
            tooltip.add(Component.literal("§7Status: §6Unclaimed"));
        }
        return true;
    }

    // Modern 1.21.1 Registry-Aware Save Hooks
    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
    }

    // Modern 1.21.1 Network Packet Syncing
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
```

### IntensifiedAnchorBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/IntensifiedAnchorBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class IntensifiedAnchorBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public IntensifiedAnchorBlockEntity(BlockPos pPos, BlockState pBlockState) {
        // Ensure you have registered INTENSIFIED_ANCHOR in ModBlockEntities
        super(ModBlockEntities.INTENSIFIED_ANCHOR.get(), pPos, pBlockState);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        // Header for the Zenith-tier block
        tooltip.add(Component.literal("    ").append(Component.literal("§bFragrance : §6Intensified Anchor")));

        if (this.getPersistentData().getBoolean("SoulBound")) {
            tooltip.add(Component.literal("§7Status: §5Soul Anchored"));
            tooltip.add(Component.literal("§7Active Buffs:"));
            // 0.8.0 Navigation & Passive Effects
            tooltip.add(Component.literal(" §6- Lava Navigation"));
            tooltip.add(Component.literal(" §e- Ghast Passivity"));
            tooltip.add(Component.literal(" §d- Wither Immunity"));
            tooltip.add(Component.literal(" §a- Regeneration II"));
            tooltip.add(Component.literal(" §9- Resistance II"));
        } else {
            tooltip.add(Component.literal("§7Status: §6Unclaimed")); // Hinting at the ritual
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
    }

    // Modern 1.21.1 Network Packet Syncing
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
```

### MaliceFragranceBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/MaliceFragranceBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import java.util.List;

public class MaliceFragranceBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    public MaliceFragranceBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.MALICE_FRAGRANCE.get(), pPos, pBlockState);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.literal("§bFragrance: §cMalice")));
        if (this.getPersistentData().getBoolean("SoulBound")) {
            tooltip.add(Component.literal("§7Status: §aSoul Bound"));
            tooltip.add(Component.literal("§7Active Effects:"));
            tooltip.add(Component.literal(" §9- Strength I"));
            tooltip.add(Component.literal(" §4- +4 Hearts"));
        } else {
            tooltip.add(Component.literal("§7Status: §6Unclaimed"));
        }
        return true;
    }

    // Modern 1.21.1 Registry-Aware Save Hooks
    @Override
    protected void saveAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.saveAdditional(compound, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider registries) {
        super.loadAdditional(compound, registries);
    }

    // Modern 1.21.1 Network Packet Syncing
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
```

### MechanicalRotaryJointBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/MechanicalRotaryJointBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public class MechanicalRotaryJointBlockEntity extends KineticBlockEntity {

    protected float lastSpeed;

    public MechanicalRotaryJointBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTARY_JOINT.get(), pos, state);
        this.lastSpeed = 0f;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        // Uses a clean, standard transport behavior layout
        behaviours.add(new JointFluidTransportBehaviour(this));
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) return;

        // 1. Force networks to recalculate if rotation flips or stops
        if (hasSpeedDirectionChanged()) {
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
            lastSpeed = getSpeed();
        }

        // 2. Active Pump Logic: Actively inject pressure directly into the pipe connections
        float speed = getSpeed();
        if (speed == 0) return;

        FluidTransportBehaviour fluidBehavior = BlockEntityBehaviour.get(level, worldPosition, FluidTransportBehaviour.TYPE);
        if (fluidBehavior != null) {
            // Calculate pressure based on speed (capped at Create's maximum 16.0f)
            float pressure = Math.min(16f, Math.abs(speed) / 16f);

            if (speed > 0) {
                // Pumping UPWARD: Push out the top face, pull into the bottom face
                fluidBehavior.addPressure(Direction.UP, false, pressure);   // false = outbound/pushing
                fluidBehavior.addPressure(Direction.DOWN, true, pressure);  // true = inbound/sucking
            } else {
                // Pumping DOWNWARD: Push out the bottom face, pull into the top face
                fluidBehavior.addPressure(Direction.DOWN, false, pressure); // false = outbound/pushing
                fluidBehavior.addPressure(Direction.UP, true, pressure);    // true = inbound/sucking
            }
        }
    }

    private boolean hasSpeedDirectionChanged() {
        if ((lastSpeed == 0) != (getSpeed() == 0)) return true;
        return (lastSpeed > 0) != (getSpeed() > 0);
    }

    // Completely stripped clean of the old non-existent methods
    public static class JointFluidTransportBehaviour extends FluidTransportBehaviour {

        public JointFluidTransportBehaviour(KineticBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            // Keeps our connection limits locked exclusively to the Y-axis (UP/DOWN)
            return direction.getAxis() == Direction.Axis.Y;
        }
    }
}
```

### MechanicalRotaryUnionBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/MechanicalRotaryUnionBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.rotaries.MechanicalRotaryUnionBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public class MechanicalRotaryUnionBlockEntity extends KineticBlockEntity {

    protected float lastSpeed;

    public MechanicalRotaryUnionBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROTARY_UNION.get(), pos, state);
        this.lastSpeed = 0f;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.add(new UnionFluidTransportBehaviour(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide) return;

        float speed = getSpeed();

        if (hasSpeedDirectionChanged()) {
            FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
            lastSpeed = speed;
        }

        if (speed == 0) return;

        FluidTransportBehaviour fluidBehavior = BlockEntityBehaviour.get(
                level, worldPosition, FluidTransportBehaviour.TYPE
        );
        if (fluidBehavior == null) return;

        Direction facing = getBlockState().getValue(MechanicalRotaryUnionBlock.FACING);
        float pressure = Math.min(16f, Math.abs(speed) / 16f);

        if (speed > 0) {
            fluidBehavior.addPressure(Direction.UP, false, pressure); // push fluid out the top
            fluidBehavior.addPressure(facing, true, pressure);        // suck fluid in from facing side
        } else {
            fluidBehavior.addPressure(Direction.UP, true, pressure);  // pull fluid in from top
            fluidBehavior.addPressure(facing, false, pressure);       // push fluid out to facing side
        }
    }

    private boolean hasSpeedDirectionChanged() {
        float speed = getSpeed();
        if ((lastSpeed == 0) != (speed == 0)) return true;
        return (lastSpeed > 0) != (speed > 0);
    }

    public static class UnionFluidTransportBehaviour extends FluidTransportBehaviour {
        public UnionFluidTransportBehaviour(KineticBlockEntity be) {
            super(be);
        }

        @Override
        public boolean canHaveFlowToward(BlockState state, Direction direction) {
            Direction facing = state.getValue(MechanicalRotaryUnionBlock.FACING);
            return direction == facing || direction == Direction.UP;
        }
    }
}
```

### SprinklerBlockEntity.java
`src/main/java/net/axell/createbeyondlimits/block/entity/SprinklerBlockEntity.java`
```java
package net.axell.createbeyondlimits.block.entity;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.fluid.SmartFluidTankBehaviour;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.block.entity.MechanicalRotaryJointBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.List;

public class SprinklerBlockEntity extends KineticBlockEntity implements IHaveGoggleInformation {

    public SmartFluidTankBehaviour fluidBehaviour;
    private int tickCounter = 0;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPRINKLER.get(), pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        this.fluidBehaviour = SmartFluidTankBehaviour.single(this, 1000);
        this.fluidBehaviour.forbidExtraction();
        behaviours.add(this.fluidBehaviour);
        // FluidTransportBehaviour removed — it was making Create treat the sprinkler
        // as a pipe and exposing fluid on all 6 faces. Capability registration in
        // ModCapabilities now restricts fluid input to only the DOWN face.
    }

    // Public getter for capability registration
    public IFluidHandler getFluidHandler() {
        return fluidBehaviour.getPrimaryHandler();
    }

    public float getEffectiveSpeed() {
        if (level == null) return getSpeed();
        var belowBE = level.getBlockEntity(this.getBlockPos().below());
        if (belowBE instanceof MechanicalRotaryJointBlockEntity mrj) {
            return -mrj.getSpeed();
        }
        return this.getSpeed();
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null || level.isClientSide) return;
        if (fluidBehaviour == null) return;

        float speed = getEffectiveSpeed();
        if (Math.abs(speed) <= 0.01f) return;

        var tank = fluidBehaviour.getPrimaryHandler();
        if (tank.getFluidInTank(0).isEmpty()) return;

        level.addParticle(
                ParticleTypes.SPLASH,
                getBlockPos().getX() + 0.5,
                getBlockPos().getY() + 0.8,
                getBlockPos().getZ() + 0.5,
                0, 0.1, 0
        );

        tickCounter++;
        int targetInterval = Math.max(5, (int) (80.0f / Math.abs(speed)));
        if (tickCounter >= targetInterval) {
            tickCounter = 0;
            executeSprinklerCycle(tank, Math.abs(speed));
        }
    }

    private void executeSprinklerCycle(IFluidHandler tank, float rpm) {
        FluidStack fluidStack = tank.getFluidInTank(0);
        int costPerCycle = 25;

        if (fluidStack.getAmount() < costPerCycle) return;

        int radius = Math.max(1, Mth.floor(rpm / 8.0));
        Fluid fluid = fluidStack.getFluid();

        boolean hasValidTargetsInRange = false;

        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                if (x * x + z * z > radius * radius) continue;

                BlockPos targetPos = null;

                for (int i = 1; i <= 5; i++) {
                    BlockPos checkPos = worldPosition.offset(x, -i, z);
                    BlockState checkState = level.getBlockState(checkPos);

                    if (checkState.getBlock() instanceof FarmBlock || checkState.is(Blocks.DIRT) || checkState.is(Blocks.GRASS_BLOCK)) {
                        targetPos = checkPos;
                        break;
                    }

                    if (checkState.getBlock() instanceof CropBlock) {
                        targetPos = checkPos.below();
                        break;
                    }
                }

                if (targetPos == null) {
                    targetPos = worldPosition.offset(x, -3, z);
                }

                BlockState targetState = level.getBlockState(targetPos);

                if (targetState.getBlock() instanceof FarmBlock) {
                    hasValidTargetsInRange = true;
                } else if (fluidKeyMatches(fluid, "nectar") && level.getBlockState(targetPos.above()).getBlock() instanceof CropBlock) {
                    hasValidTargetsInRange = true;
                }

                applyFluidEffect(targetPos, fluid);
            }
        }

        if (hasValidTargetsInRange) {
            tank.drain(new FluidStack(fluid, costPerCycle), IFluidHandler.FluidAction.EXECUTE);
            notifyUpdate();
            setChanged();
        }
    }

    private boolean applyFluidEffect(BlockPos pos, Fluid fluid) {
        BlockState state = level.getBlockState(pos);

        if (fluid.isSame(net.minecraft.world.level.material.Fluids.WATER) || fluid.is(FluidTags.WATER)) {
            if (state.getBlock() instanceof FarmBlock && state.getValue(FarmBlock.MOISTURE) < 7) {
                level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, 7), 3);
                return true;
            }
        }

        if (fluid.isSame(net.minecraft.world.level.material.Fluids.LAVA) || fluid.is(FluidTags.LAVA)) {
            if (state.getBlock() instanceof FarmBlock) {
                if (level.random.nextInt(100) < 2) {
                    BlockState conversionState = level.random.nextBoolean() ? Blocks.TUFF.defaultBlockState() : Blocks.GRANITE.defaultBlockState();
                    level.setBlock(pos, conversionState, 3);
                    return true;
                }
            }
        }

        if (fluidKeyMatches(fluid, "nectar")) {
            BlockPos cropPos = pos.above();
            BlockState cropState = level.getBlockState(cropPos);

            if (cropState.getBlock() instanceof CropBlock crop && !crop.isMaxAge(cropState)) {
                if (level instanceof ServerLevel serverLevel && serverLevel.random.nextInt(100) < 30) {
                    crop.growCrops(serverLevel, cropPos, cropState);
                    return true;
                }
            }
        }

        return false;
    }

    private boolean fluidKeyMatches(Fluid fluid, String path) {
        ResourceLocation fluidKey = net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fluid);
        return fluidKey.getNamespace().equals("createbeyondlimits") && fluidKey.getPath().equals(path);
    }

    public IFluidHandler getCapabilityFluidHandler(Direction contextSide) {
        if (this.fluidBehaviour != null) {
            return this.fluidBehaviour.getPrimaryHandler();
        }
        return null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.translatable("createbeyondlimits.sprinkler.goggles.header")
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xFFFFFF))));

        if (fluidBehaviour == null) return true;
        var tank = fluidBehaviour.getPrimaryHandler();

        if (tank.getFluidInTank(0).isEmpty()) {
            tooltip.add(Component.literal("   Empty").withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0xAAAAAA))));
        } else {
            tooltip.add(Component.literal("   ")
                    .append(tank.getFluidInTank(0).getHoverName())
                    .append(Component.literal(" (" + tank.getFluidInTank(0).getAmount() + "/" + tank.getTankCapacity(0) + " mB)"))
                    .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x5555FF))));
        }

        double rpm = Math.abs(getEffectiveSpeed());
        double radius = rpm / 8.0;

        tooltip.add(Component.literal("   Range: " + String.format("%.1f", radius) + " blocks")
                .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(0x55FF55))));

        return true;
    }
}
```

## Rotaries

### MechanicalRotaryJointBlock.java
`src/main/java/net/axell/createbeyondlimits/block/rotaries/MechanicalRotaryJointBlock.java`
```java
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
```

### MechanicalRotaryUnionBlock.java
`src/main/java/net/axell/createbeyondlimits/block/rotaries/MechanicalRotaryUnionBlock.java`
```java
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
    public Direction.Axis getAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return Direction.Axis.Y;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {

        /* If the block is facing North:
             North = Pipe (No shaft)
             East  = Shaft
             West  = Shaft
             South = Nothing (No shaft)
             Up    = Pipe (No shaft)
             Down  = Shaft
         */

        // This is based on the block's current facing.
        // We use the 'facing' variable to rotate our "logic" map.
        Direction facing = state.getValue(FACING);

        // If the block is facing North:
        // North side is the front, so pipe (No shaft)
        // East and West are your sides (Shaft)
        // Down is your source (Shaft)

        // You can represent this as a set of rules relative to the facing direction
        if (face == Direction.DOWN) return true;// Down is always a shaft in your setup
        if (face == Direction.UP) return true;// Up is always a shaft in your setup

        // Use a switch to handle rotation relative to the block's facing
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
    public Class<MechanicalRotaryUnionBlockEntity> getBlockEntityClass() {
        return MechanicalRotaryUnionBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends MechanicalRotaryUnionBlockEntity> getBlockEntityType() {
        return ModBlockEntities.ROTARY_UNION.get();
    }
}
```
