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