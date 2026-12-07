package net.axell.createbeyondlimits.client.lodestone;

import net.axell.createbeyondlimits.BeyondLimits;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import team.lodestar.lodestone.systems.postprocess.PostProcessHandler;
import team.lodestar.lodestone.systems.postprocess.PostProcessor;

/**
 * Client-only Lodestone integration for thermal bloom / heat-haze post-processing effects.
 *
 * Manages rendering instances through {@link PostProcessor} subclasses registered with {@link PostProcessHandler}.
 * All methods safely guard against Lodestone not being available.
 */
public class LodestoneIntegration {

    // Thermal bloom and heat-haze post-processing pipeline IDs
    public static final ResourceLocation THERMAL_BLOOM =
            ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "thermal_bloom");
    public static final ResourceLocation THERMAL_HEAT_HAZE =
            ResourceLocation.fromNamespaceAndPath(BeyondLimits.MODID, "thermal_heat_haze");

    private static ThermalBloomPostProcessor bloomProcessor;
    private static ThermalHeatHazePostProcessor heatHazeProcessor;

    private LodestoneIntegration() {
    }

    /**
     * Returns {@code true} if Lodestone is available and ready to use.
     */
    public static boolean isLodestoneReady() {
        try {
            Class.forName("team.lodestar.lodestone.modules.rendering.postprocess.PostProcessHandler");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Initialize Lodestone post-processors. Call once during client setup.
     */
    public static void init() {
        if (!isLodestoneReady()) return;
        bloomProcessor = new ThermalBloomPostProcessor();
        heatHazeProcessor = new ThermalHeatHazePostProcessor();
        PostProcessHandler.addInstance(bloomProcessor);
        PostProcessHandler.addInstance(heatHazeProcessor);

        // Force enable immediately on launch for testing
        enableThermalBloom();
        enableHeatHaze();
    }

    /**
     * Enable the thermal bloom post-processing effect.
     */
    public static void enableThermalBloom() {
        if (bloomProcessor != null) {
            bloomProcessor.setActive(true);
        }
    }

    /**
     * Disable the thermal bloom post-processing effect.
     */
    public static void disableThermalBloom() {
        if (bloomProcessor != null) {
            bloomProcessor.setActive(false);
        }
    }

    /**
     * Enable the thermal heat-haze post-processing effect.
     */
    public static void enableHeatHaze() {
        if (heatHazeProcessor != null) {
            heatHazeProcessor.setActive(true);
        }
    }

    /**
     * Disable the thermal heat-haze post-processing effect.
     */
    public static void disableHeatHaze() {
        if (heatHazeProcessor != null) {
            heatHazeProcessor.setActive(false);
        }
    }

    /**
     * Set the bloom color and intensity uniforms dynamically.
     * Called every frame while the effect is active.
     */
    public static void setBloomUniforms(float r, float g, float b, float a, float intensity) {
        if (bloomProcessor != null && bloomProcessor.isActive()) {
            bloomProcessor.setUniforms(r, g, b, a, intensity);
        }
    }

    /**
     * Set the heat-haze color and intensity uniforms dynamically.
     * Called every frame while the effect is active.
     */
    public static void setHeatHazeUniforms(float r, float g, float b, float a, float intensity) {
        if (heatHazeProcessor != null && heatHazeProcessor.isActive()) {
            heatHazeProcessor.setUniforms(r, g, b, a, intensity);
        }
    }

    /**
     * Check whether the thermal bloom effect is currently active.
     */
    public static boolean isThermalBloomActive() {
        return bloomProcessor != null && bloomProcessor.isActive();
    }

    /**
     * Check whether the thermal heat-haze effect is currently active.
     */
    public static boolean isHeatHazeActive() {
        return heatHazeProcessor != null && heatHazeProcessor.isActive();
    }

    /**
     * Post-processor for the thermal bloom effect.
     * Renders a color-tinted additive bloom overlay on the screen.
     */
    public static class ThermalBloomPostProcessor extends PostProcessor {

        private float uR = 1.0f, uG = 0.5f, uB = 0.2f, uA = 0.45f;
        private float uIntensity = 1.5f;

        public ThermalBloomPostProcessor() {
            this.setActive(false);
        }

        @Override
        public ResourceLocation getPostChainLocation() {
            return THERMAL_BLOOM;
        }

        @Override
        public void beforeProcess(Matrix4f viewModelMatrix) {
            if (effects != null) {
                for (var e : effects) {
                    e.safeGetUniform("uColor").set(uR, uG, uB, uA);
                    e.safeGetUniform("uIntensity").set(uIntensity);
                }
            }
        }

        @Override
        public void afterProcess() {
            // Handled natively by Minecraft's PostChain framebuffer system
        }

        public void setUniforms(float r, float g, float b, float a, float intensity) {
            this.uR = r;
            this.uG = g;
            this.uB = b;
            this.uA = a;
            this.uIntensity = intensity;
        }
    }

    /**
     * Post-processor for the thermal heat-haze effect.
     * Renders a screen-distortion / heat-haze overlay.
     */
    public static class ThermalHeatHazePostProcessor extends PostProcessor {

        private float uR = 1.0f, uG = 0.6f, uB = 0.1f, uA = 0.35f;
        private float uIntensity = 1.2f;

        public ThermalHeatHazePostProcessor() {
            this.setActive(false);
        }

        @Override
        public ResourceLocation getPostChainLocation() {
            return THERMAL_HEAT_HAZE;
        }

        @Override
        public void beforeProcess(Matrix4f viewModelMatrix) {
            if (effects != null) {
                for (var e : effects) {
                    e.safeGetUniform("uColor").set(uR, uG, uB, uA);
                    e.safeGetUniform("uIntensity").set(uIntensity);
                }
            }
        }

        @Override
        public void afterProcess() {
            // Handled natively by Minecraft's PostChain framebuffer system
        }

        public void setUniforms(float r, float g, float b, float a, float intensity) {
            this.uR = r;
            this.uG = g;
            this.uB = b;
            this.uA = a;
            this.uIntensity = intensity;
        }
    }
}