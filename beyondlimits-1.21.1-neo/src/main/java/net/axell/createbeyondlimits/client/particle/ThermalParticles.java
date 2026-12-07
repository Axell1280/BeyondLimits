package net.axell.createbeyondlimits.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

import java.util.Random;

public class ThermalParticles {

    private static final Random RANDOM = new Random();

    // --- Thermal theme colours ---
    // Heat haze: deep orange to red
    public static final Vector3f HEAT_COLOUR = new Vector3f(1.0f, 0.4f, 0.1f);
    // Superheat glow: bright yellow-white
    public static final Vector3f SUPERHEAT_COLOUR = new Vector3f(1.0f, 0.9f, 0.4f);
    // Steam: pale grey-white
    public static final Vector3f STEAM_COLOUR = new Vector3f(0.8f, 0.8f, 0.9f);
    // Flow: molten orange
    public static final Vector3f FLOW_COLOUR = new Vector3f(1.0f, 0.5f, 0.0f);

    /**
     * Spawn rising heat-haze particles above a hot block (conductor / outflow).
     * Intensity 0.0-1.0 controls particle count and size.
     */
    public static void spawnHeat(Level level, double x, double y, double z, float intensity) {
        if (level == null || !level.isClientSide) return;
        // Lower particle count for less intensive effects
        int count = (int) (1 + intensity * 2);
        for (int i = 0; i < count; i++) {
            double px = x + (RANDOM.nextDouble() - 0.5) * 0.6;
            double py = y + 0.5 + RANDOM.nextDouble() * 1.2;
            double pz = z + (RANDOM.nextDouble() - 0.5) * 0.6;
            double dx = (RANDOM.nextDouble() - 0.5) * 0.02;
            double dy = 0.03 + RANDOM.nextDouble() * 0.04;
            double dz = (RANDOM.nextDouble() - 0.5) * 0.02;
            float size = 0.5f + RANDOM.nextFloat() * intensity * 0.5f;
            level.addParticle(new DustParticleOptions(HEAT_COLOUR, size), px, py, pz, dx, dy, dz);
        }
    }

    /**
     * Spawn superheat glow particles (brighter, larger) for very hot conductors.
     */
    public static void spawnSuperheat(Level level, double x, double y, double z) {
        if (level == null || !level.isClientSide) return;
        for (int i = 0; i < 3; i++) {
            double px = x + (RANDOM.nextDouble() - 0.5) * 0.8;
            double py = y + 0.5 + RANDOM.nextDouble() * 1.5;
            double pz = z + (RANDOM.nextDouble() - 0.5) * 0.8;
            double dx = (RANDOM.nextDouble() - 0.5) * 0.03;
            double dy = 0.05 + RANDOM.nextDouble() * 0.05;
            double dz = (RANDOM.nextDouble() - 0.5) * 0.03;
            level.addParticle(new DustParticleOptions(SUPERHEAT_COLOUR, 1.0f + RANDOM.nextFloat() * 0.5f), px, py, pz, dx, dy, dz);
            level.addParticle(ParticleTypes.FLAME, px, py, pz, dx * 0.5, dy * 0.5, dz * 0.5);
        }
    }

    /**
     * Spawn steam particles (pale grey-white, drifting upward slowly).
     */
    public static void spawnSteam(Level level, double x, double y, double z) {
        if (level == null || !level.isClientSide) return;
        for (int i = 0; i < 2; i++) {
            double px = x + (RANDOM.nextDouble() - 0.5) * 0.4;
            double py = y + 0.5 + RANDOM.nextDouble() * 0.8;
            double pz = z + (RANDOM.nextDouble() - 0.5) * 0.4;
            double dx = (RANDOM.nextDouble() - 0.5) * 0.01;
            double dy = 0.02 + RANDOM.nextDouble() * 0.03;
            double dz = (RANDOM.nextDouble() - 0.5) * 0.01;
            level.addParticle(new DustParticleOptions(STEAM_COLOUR, 0.6f + RANDOM.nextFloat() * 0.4f), px, py, pz, dx, dy, dz);
        }
    }

    /**
     * Spawn flow particles inside a pipe, drifting in a given direction.
     * @param dirX, dirY, dirZ direction of flow (normalized)
     */
    public static void spawnFlow(Level level, double x, double y, double z, float dirX, float dirY, float dirZ) {
        if (level == null || !level.isClientSide) return;
        if (level.getGameTime() % 2 != 0) return;
        for (int i = 0; i < 1; i++) {
            double px = x + 0.5 + (RANDOM.nextDouble() - 0.5) * 0.3;
            double py = y + 0.5 + (RANDOM.nextDouble() - 0.5) * 0.3;
            double pz = z + 0.5 + (RANDOM.nextDouble() - 0.5) * 0.3;
            double dx = dirX * 0.05 + (RANDOM.nextDouble() - 0.5) * 0.02;
            double dy = dirY * 0.05 + (RANDOM.nextDouble() - 0.5) * 0.02;
            double dz = dirZ * 0.05 + (RANDOM.nextDouble() - 0.5) * 0.02;
            level.addParticle(new DustParticleOptions(FLOW_COLOUR, 0.7f), px, py, pz, dx, dy, dz);
        }
    }

    /**
     * Spawn a small burst of embers when a block dumps or siphons fluid.
     */
    public static void spawnBurst(Level level, double x, double y, double z) {
        if (level == null || !level.isClientSide) return;
        for (int i = 0; i < 6; i++) {
            double angle = RANDOM.nextDouble() * 2 * Math.PI;
            double radius = RANDOM.nextDouble() * 0.4;
            double px = x + Math.cos(angle) * radius;
            double py = y + 0.3 + RANDOM.nextDouble() * 0.4;
            double pz = z + Math.sin(angle) * radius;
            double dx = Math.cos(angle) * 0.04;
            double dy = 0.03 + RANDOM.nextDouble() * 0.05;
            double dz = Math.sin(angle) * 0.04;
            level.addParticle(new DustParticleOptions(FLOW_COLOUR, 0.6f), px, py, pz, dx, dy, dz);
            level.addParticle(ParticleTypes.SMOKE, px, py, pz, dx * 0.5, dy * 0.3, dz * 0.5);
        }
    }

    public static Level clientLevel() {
        return Minecraft.getInstance().level;
    }
}
