package net.axell.createbeyondlimits.client.model;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ThermalPipeBakedModel extends BakedModelWrapper<BakedModel> {

    public static final ModelProperty<Map<Direction, Boolean>> RIMS_PROPERTY = new ModelProperty<>();
    public static final ModelProperty<Map<Direction, Boolean>> RIM_CONNECTORS_PROPERTY = new ModelProperty<>();
    public static final ModelProperty<Map<Direction, Boolean>> CONNECTIONS_PROPERTY = new ModelProperty<>();
    public static final ModelProperty<Boolean> CASING_PROPERTY = new ModelProperty<>();

    private final BakedModel casingModel;
    private final Map<Direction, BakedModel> rimModels;
    private final Map<Direction, BakedModel> rimConnectorModels;
    private final Map<Direction, BakedModel> connectionModels;

    public ThermalPipeBakedModel(BakedModel originalModel, BakedModel casingModel,
                                 Map<Direction, BakedModel> rimModels,
                                 Map<Direction, BakedModel> rimConnectorModels,
                                 Map<Direction, BakedModel> connectionModels) {
        super(originalModel);
        this.casingModel = casingModel;
        this.rimModels = rimModels;
        this.rimConnectorModels = rimConnectorModels;
        this.connectionModels = connectionModels;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData extraData, @Nullable RenderType renderType) {
        List<BakedQuad> quads = new ArrayList<>(super.getQuads(state, side, rand, extraData, renderType));

        if (state == null) {
            return quads;
        }

        // 1. Center Casing
        Boolean drawCasing = extraData.get(CASING_PROPERTY);
        if (Boolean.TRUE.equals(drawCasing) && casingModel != null) {
            quads.addAll(casingModel.getQuads(state, side, rand, extraData, renderType));
        }

        // 2. Straight Pipe Connections (Between 2 connected pipe segments)
        Map<Direction, Boolean> connectionMap = extraData.get(CONNECTIONS_PROPERTY);
        if (connectionMap != null) {
            for (Direction dir : Direction.values()) {
                if (Boolean.TRUE.equals(connectionMap.get(dir))) {
                    BakedModel connModel = connectionModels.get(dir);
                    if (connModel != null) {
                        quads.addAll(connModel.getQuads(state, side, rand, extraData, renderType));
                    }
                }
            }
        }

        // 3. Rim Connectors (Behind an open end rim)
        Map<Direction, Boolean> connectorMap = extraData.get(RIM_CONNECTORS_PROPERTY);
        if (connectorMap != null) {
            for (Direction dir : Direction.values()) {
                if (Boolean.TRUE.equals(connectorMap.get(dir))) {
                    BakedModel connectorModel = rimConnectorModels.get(dir);
                    if (connectorModel != null) {
                        quads.addAll(connectorModel.getQuads(state, side, rand, extraData, renderType));
                    }
                }
            }
        }

        // 4. Open End Rims
        Map<Direction, Boolean> rimMap = extraData.get(RIMS_PROPERTY);
        if (rimMap != null) {
            for (Direction dir : Direction.values()) {
                if (Boolean.TRUE.equals(rimMap.get(dir))) {
                    BakedModel rimModel = rimModels.get(dir);
                    if (rimModel != null) {
                        quads.addAll(rimModel.getQuads(state, side, rand, extraData, renderType));
                    }
                }
            }
        }

        return quads;
    }
}