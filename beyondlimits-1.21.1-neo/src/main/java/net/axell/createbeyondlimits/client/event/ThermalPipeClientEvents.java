package net.axell.createbeyondlimits.client.event;

import net.axell.createbeyondlimits.BeyondLimits;
import net.axell.createbeyondlimits.block.ModBlocks;
import net.axell.createbeyondlimits.client.model.ThermalPipeBakedModel;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;
import java.util.Map;

@EventBusSubscriber(modid = BeyondLimits.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ThermalPipeClientEvents {

    private static final ResourceLocation CASING_RL = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/casing");

    @SubscribeEvent
    public static void onRegisterAdditionalModels(ModelEvent.RegisterAdditional event) {
        event.register(ModelResourceLocation.standalone(CASING_RL));

        for (Direction dir : Direction.values()) {
            ResourceLocation rimRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/rim/" + dir.getName());
            ResourceLocation rimConnectorRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/rim_connector/" + dir.getName());
            ResourceLocation connectionRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/connection/" + dir.getName());

            event.register(ModelResourceLocation.standalone(rimRl));
            event.register(ModelResourceLocation.standalone(rimConnectorRl));
            event.register(ModelResourceLocation.standalone(connectionRl));
        }
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        BakedModel casingModel = event.getModels().get(ModelResourceLocation.standalone(CASING_RL));

        Map<Direction, BakedModel> rimModels = new EnumMap<>(Direction.class);
        Map<Direction, BakedModel> rimConnectorModels = new EnumMap<>(Direction.class);
        Map<Direction, BakedModel> connectionModels = new EnumMap<>(Direction.class);

        for (Direction dir : Direction.values()) {
            ResourceLocation rimRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/rim/" + dir.getName());
            ResourceLocation rimConnectorRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/rim_connector/" + dir.getName());
            ResourceLocation connectionRl = ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "block/thermal_pipe/connection/" + dir.getName());

            rimModels.put(dir, event.getModels().get(ModelResourceLocation.standalone(rimRl)));
            rimConnectorModels.put(dir, event.getModels().get(ModelResourceLocation.standalone(rimConnectorRl)));
            connectionModels.put(dir, event.getModels().get(ModelResourceLocation.standalone(connectionRl)));
        }

        for (BlockState state : ModBlocks.THERMAL_PIPE.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);

            event.getModels().computeIfPresent(location, (loc, originalModel) ->
                    new ThermalPipeBakedModel(originalModel, casingModel, rimModels, rimConnectorModels, connectionModels)
            );
        }
    }
}