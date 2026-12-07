# CLIENT - All Client Related Classes

## Client Core

### CBLPartialModels.java
`src/main/java/net/axell/createbeyondlimits/client/CBLPartialModels.java`
```java
package net.axell.createbeyondlimits.client;

import com.mojang.logging.LogUtils;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

public class CBLPartialModels {


    public static final PartialModel
            AROMA_DISPERSER_COG  = block("aroma/aroma_disperser_cog"),
            AROMA_DISPERSER_AXIS = block("aroma/aroma_disperser_axis"),
            AROMA_DISPERSER_CORE = block("aroma/aroma_disperser_core"),
            SPRINKLER_BASE = block("sprinkler_base"),
            SPRINKLER_HEAD = block("sprinkler_head"),
            ROTARY_JOINT_COG = block("rotary_joint_cog"),
            ROTARY_JOINT_CASING= block("rotary_joint_casing"),
            ROTARY_UNION_CASING_NORTH = block("rotary_union/casing_north"),
            ROTARY_UNION_CASING_EAST  = block("rotary_union/casing_east"),
            ROTARY_UNION_CASING_SOUTH = block("rotary_union/casing_south"),
            ROTARY_UNION_CASING_WEST  = block("rotary_union/casing_west"),
            ROTARY_UNION_SHAFT_V = block("rotary_joint_varients/2_shaft_sidesdown/rotary_joint_shaft_v"),
            ROTARY_UNION_SHAFT_H = block("rotary_joint_varients/2_shaft_sidesdown/rotary_joint_shaft_h");
    /**
     * Call this inside your client setup event class (e.g., your FMLClientSetupEvent)
     * to force class loading and proper registration during the baking phase.
     */
    public static void init() {
        LOGGER.info("[CBL] Initializing and registering custom partial models...");
    }

    private static PartialModel block(String path) {
        // Direct ResourceLocation definition pointing to assets/createbeyondlimits/models/block/...
        return  PartialModel.of(
                ResourceLocation.fromNamespaceAndPath(
                        "createbeyondlimits",
                        "block/" + path)
        );
    }

    private static final Logger LOGGER = LogUtils.getLogger();
}
```

### ClientEvents.java
`src/main/java/net/axell/createbeyondlimits/client/ClientEvents.java`
```java
package net.axell.createbeyondlimits.client;

import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.client.render.MechanicalRotaryJointRenderer;
import net.axell.createbeyondlimits.client.render.MechanicalRotaryUnionRenderer;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.axell.createbeyondlimits.client.render.SprinklerRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void renderGui(RenderGuiLayerEvent.Post event) {
        // BYPASS: Do not use the event object for the tracker.
        // Minecraft.getInstance() is global and has access to the active DeltaTracker.
        float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);

        TotemAnimationRenderer.render(event.getGuiGraphics(), partialTick);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        // This links your BlockEntity to the SprinklerRenderer
        event.registerBlockEntityRenderer(ModBlockEntities.SPRINKLER.get(), SprinklerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ROTARY_JOINT.get(), MechanicalRotaryJointRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.ROTARY_UNION.get(), MechanicalRotaryUnionRenderer::new);
    }
}
```

### ModCapabilities.java
`src/main/java/net/axell/createbeyondlimits/client/ModCapabilities.java`
```java
package net.axell.createbeyondlimits.client;

import net.axell.createbeyondlimits.block.ModBlockEntities;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

@EventBusSubscriber(modid = "createbeyondlimits", bus = EventBusSubscriber.Bus.MOD)
public class ModCapabilities {

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Expose IFluidHandler on the sprinkler's DOWN face only.
        // This replaces FluidTransportBehaviour and stops pipes connecting from all sides.
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.SPRINKLER.get(),
                (be, side) -> (side == null || side == Direction.DOWN)
                        ? be.getFluidHandler()
                        : null
        );
    }
}
```

### TotemAnimationRenderer.java
`src/main/java/net/axell/createbeyondlimits/client/TotemAnimationRenderer.java`
```java
package net.axell.createbeyondlimits.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TotemAnimationRenderer {
    private static boolean active = false;
    private static int ticks = 0;
    private static Item animItem;

    public static void start(Item item) {
        animItem = item;
        ticks = 0;
        active = true;
    }

    // MATCH THIS SIGNATURE: (GuiGraphics, float)
    public static void render(GuiGraphics gfx, float partialTick) {
        if (!active) return;
        ticks++;

        Minecraft mc = Minecraft.getInstance();
        float progress = ticks / 20F;

        float alpha = 1F;
        if (progress < 0.2F) alpha = progress / 0.2F;
        if (progress > 0.8F) alpha = (1F - progress) / 0.2F;

        int cx = gfx.guiWidth() / 2;
        int cy = gfx.guiHeight() / 2;

        PoseStack ps = gfx.pose();
        ps.pushPose();
        ps.translate(cx - 8, cy - 8, 0);
        ps.scale(3F, 3F, 3F);

        gfx.renderItem(new ItemStack(animItem), 0, 0);

        ps.popPose();

        spawnStar(mc, progress);

        if (ticks >= 20) active = false;
    }

    private static void spawnStar(Minecraft mc, float progress) {
        if (mc.level == null) return;

        for (int i = 0; i < 8; i++) {
            double angle = mc.level.random.nextDouble() * Math.PI * 2;
            double speed = 0.2 + progress * 0.3;

            mc.level.addParticle(
                    ParticleTypes.END_ROD,
                    mc.player.getX(),
                    mc.player.getY() + 1.0,
                    mc.player.getZ(),
                    Math.cos(angle) * speed,
                    0.05,
                    Math.sin(angle) * speed
            );
        }
    }
}
```

## Client Renderers

### AromaDisperserInstance.java
`src/main/java/net/axell/createbeyondlimits/client/render/AromaDisperserInstance.java`
```java
package net.axell.createbeyondlimits.client.render;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visual.BlockEntityVisual;
import net.axell.createbeyondlimits.block.entity.AromaDisperserBlockEntity;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Consumer;

public class AromaDisperserInstance implements BlockEntityVisual<AromaDisperserBlockEntity> {

    private final AromaDisperserBlockEntity blockEntity;
    private RotatingInstance coreModel;

    public AromaDisperserInstance(VisualizationContext context, AromaDisperserBlockEntity blockEntity, float partialTick) {
        this.blockEntity = blockEntity;

        // Converts your separate _core partial model into Flywheel's preferred format
        dev.engine_room.flywheel.api.model.Model flywheelModel =
                dev.engine_room.flywheel.lib.model.Models.partial(CBLPartialModels.AROMA_DISPERSER_CORE);

        // Tell Flywheel to handle rendering this core model dynamically on the GPU
        this.coreModel = context.instancerProvider()
                .instancer(AllInstanceTypes.ROTATING, flywheelModel)
                .createInstance();
    }

    @Override
    public void update(float partialTick) {
        if (coreModel != null) {
            BlockState state = blockEntity.getBlockState();

            // Safe directional check matching our new HorizontalKineticBlock properties
            Direction facing = state.hasProperty(HorizontalKineticBlock.HORIZONTAL_FACING)
                    ? state.getValue(HorizontalKineticBlock.HORIZONTAL_FACING)
                    : Direction.NORTH;

            // Calculate the stationary rotation adjustment angle based on block placement
            float horizontalAngle = switch (facing) {
                case EAST -> 90f;
                case SOUTH -> 180f;
                case WEST -> 270f;
                default -> 0f; // NORTH
            };

            // 1. Run base setups to pull kinetic variables
            coreModel.setup(blockEntity);

            // 2. Invert the speed value to preserve counter-rotation logic on the GPU
            coreModel.setRotationalSpeed(-blockEntity.getSpeed());

            // 3. FIX: Safely cast the block to KineticBlock to fetch its true rotation axis
            Direction.Axis kineticAxis = Direction.Axis.Y;
            if (state.getBlock() instanceof com.simibubi.create.content.kinetics.base.KineticBlock kineticBlock) {
                kineticAxis = kineticBlock.getRotationAxis(state);
            }

            float baseOffset = blockEntity.getRotationAngleOffset(kineticAxis);

            // 4. Apply the final combined offset
            coreModel.setRotationOffset(baseOffset - horizontalAngle);

            // 5. Update its absolute position coordinates in the world
            coreModel.setPosition(blockEntity.getBlockPos());
        }
    }


    @Override
    public void collectCrumblingInstances(Consumer<Instance> consumer) {
        if (coreModel != null) {
            consumer.accept(coreModel);
        }
    }

    @Override
    public void delete() {
        if (coreModel != null) {
            coreModel.delete();
        }
    }
}
```

### AromaDisperserRenderer.java
`src/main/java/net/axell/createbeyondlimits/client/render/AromaDisperserRenderer.java`
```java
package net.axell.createbeyondlimits.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.axell.createbeyondlimits.block.entity.AromaDisperserBlockEntity;
import net.axell.createbeyondlimits.client.CBLPartialModels;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

public class AromaDisperserRenderer implements BlockEntityRenderer<AromaDisperserBlockEntity> {

    private static final ResourceLocation BEAM_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");

    public AromaDisperserRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(AromaDisperserBlockEntity be, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int combinedLight, int combinedOverlay) {

        float speed = be.getSpeed();
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = (speed != 0) ? (time * speed * 0.05f) % 360f : 0f;

        // Renders Kinetic Visuals
        renderModel(CBLPartialModels.AROMA_DISPERSER_AXIS, be, poseStack, buffer, combinedLight, combinedOverlay, 0.0f, angle);
        renderModel(CBLPartialModels.AROMA_DISPERSER_COG, be, poseStack, buffer, combinedLight, combinedOverlay, 0.0f, angle);
        renderModel(CBLPartialModels.AROMA_DISPERSER_CORE, be, poseStack, buffer, combinedLight, combinedOverlay, 0.78125f, -angle);

        if (speed != 0 && be.getLevel() != null) {
            // 0xAA66CCFF represents the color in hex format (Alpha, Red, Green, Blue)
            // 0xAA is the alpha (transparency), 66 is red, CC is green, FF is blue
            int color = 0xAA66CCFF;

            BeaconRenderer.renderBeaconBeam(
                    poseStack,
                    buffer,
                    BEAM_LOCATION,
                    partialTicks,
                    1.0f,               // textureScale
                    be.getLevel().getGameTime(),
                    0,                  // yOffset
                    256,                // height
                    color,              // Your packed int color
                    0.15f,              // beamRadius
                    0.2f                // glowRadius
            );
        }

        renderItems(be, poseStack, buffer, combinedLight, combinedOverlay);
    }

    private void renderModel(PartialModel model, AromaDisperserBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay, float yOff, float rot) {
        ps.pushPose();
        ps.translate(0.5f, yOff, 0.5f);
        ps.mulPose(Axis.YP.rotationDegrees(rot));
        ps.translate(-0.5f, -yOff, -0.5f);

        CachedBuffers.partial(model, be.getBlockState())
                .light(light)
                .overlay(overlay)
                .renderInto(ps, buf.getBuffer(RenderType.cutout()));
        ps.popPose();
    }

    private void renderItems(AromaDisperserBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Direction facing = be.getBlockState().hasProperty(HorizontalKineticBlock.HORIZONTAL_FACING)
                ? be.getBlockState().getValue(HorizontalKineticBlock.HORIZONTAL_FACING) : Direction.NORTH;

        float rot = switch (facing) {
            case EAST -> 90f;
            case SOUTH -> 180f;
            case WEST -> 270f;
            default -> 0f;
        };

        ps.pushPose();
        ps.translate(0.5f, 0.5f, 0.5f);
        ps.mulPose(Axis.YP.rotationDegrees(-rot));
        ps.translate(-0.5f, -0.5f, -0.5f);

        renderSlot(be.inventory.getStackInSlot(0), 0.3125f, ps, buf, light, overlay);
        renderSlot(be.inventory.getStackInSlot(1), 0.6875f, ps, buf, light, overlay);

        ps.popPose();
    }

    private void renderSlot(ItemStack stack, float xOffset, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        if (stack.isEmpty()) return;
        ps.pushPose();
        ps.translate(xOffset, 0.125f, -0.005f);
        ps.scale(0.25f, 0.25f, 0.25f);
        ps.mulPose(Axis.YP.rotationDegrees(180f));

        Minecraft.getInstance().getItemRenderer().renderStatic(
                stack, ItemDisplayContext.FIXED, light, overlay, ps, buf, null, 0
        );

        ps.popPose();
    }
}
```

### MechanicalRotaryJointRenderer.java
`src/main/java/net/axell/createbeyondlimits/client/render/MechanicalRotaryJointRenderer.java`
```java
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

        // 1. Casing is handled by blockstate.json. DO NOT render it here to avoid Z-Fighting.

        // 2. Render Rotating Cog
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        float speed = be.getSpeed();
        float time = AnimationTickHolder.getRenderTime(be.getLevel());
        float angle = (time * speed * 3f / 10f) % 360;

        ms.mulPose(Axis.YP.rotationDegrees(angle));

        // Scale slightly to prevent Z-fighting with casing
        ms.scale(0.999f, 1.0001f, 0.999f);

        ms.translate(-0.5, -0.5, -0.5);

        CachedBuffers.partial(CBLPartialModels.ROTARY_JOINT_COG, be.getBlockState())
                .light(light)
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        ms.popPose();
    }
}
```

### MechanicalRotaryUnionRenderer.java
`src/main/java/net/axell/createbeyondlimits/client/render/MechanicalRotaryUnionRenderer.java`
```java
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

        // Render moving shafts only
        renderSpinningShaft(ms, buffer, CBLPartialModels.ROTARY_UNION_SHAFT_V, be, false, 0, light);
        renderSpinningShaft(ms, buffer, CBLPartialModels.ROTARY_UNION_SHAFT_H, be, true, getRotationDegrees(facing), light);
    }

    private void renderSpinningShaft(PoseStack ms, MultiBufferSource buffer, PartialModel model,
                                     MechanicalRotaryUnionBlockEntity be, boolean horizontal, float yRot, int light) {
        if (model == null || model.get() == null) return;

        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);

        float speed = be.getSpeed();
        float angle = (AnimationTickHolder.getRenderTime(be.getLevel()) * speed * 3f / 10f) % 360;

        if (horizontal) {
            ms.mulPose(Axis.YP.rotationDegrees(yRot));
            ms.mulPose(Axis.XP.rotationDegrees(angle));
        } else {
            ms.mulPose(Axis.YP.rotationDegrees(angle));
        }

        ms.scale(0.999f, 1.0001f, 0.999f);
        ms.translate(-0.5, -0.5, -0.5);

        CachedBuffers.partial(model, be.getBlockState())
                .light(light) // Fixed: Now using dynamic lighting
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
```

### SprinklerRenderer.java
`src/main/java/net/axell/createbeyondlimits/client/render/SprinklerRenderer.java`
```java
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
                .light(light) // 🟢 FIXED DIMNESS: Feeds block/sky light to the base model
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        // 2. Draw the Head
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);

        float rotation = 0.0f;
        float speed = be.getEffectiveSpeed();

        if (Math.abs(speed) > 0.01f) {
            long time = be.getLevel().getGameTime();
            int ticksPerStep = Math.max(1, (int) (80.0f / Math.abs(speed)));
            rotation = (float) ((time / ticksPerStep) * 30.0f);
        }

        ms.mulPose(Axis.YP.rotationDegrees(rotation));

        // 🟢 PREVENT Z-FIGHTING: Apply a safe minute scale offset here too just in case
        // the head meshes tightly against the base stem.
        ms.scale(1.0001f, 1.0001f, 1.0001f);

        ms.translate(-0.5, 0, -0.5);

        CachedBuffers.partial(CBLPartialModels.SPRINKLER_HEAD, be.getBlockState())
                .light(light) // 🟢 FIXED DIMNESS: Feeds block/sky light to the rotating head
                .renderInto(ms, buffer.getBuffer(RenderType.cutout()));

        ms.popPose();
    }
}
```
