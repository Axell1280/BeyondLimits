package net.axell.createbeyondlimits.block.custom.thermal.conductor.client;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.List;

public class ConductorGogglesProvider {

    private static final float BURN_THRESHOLD = 100.0f;

    private ConductorGogglesProvider() {
    }

    public static void appendGoggleTooltips(List<Component> tooltip, float currentTemp, float flowPercentage, Fluid activeFluid) {
        tooltip.add(Component.literal("    ")
                .append(Component.translatable("block.createbeyondlimits.thermal_conductor"))
                .withStyle(ChatFormatting.GOLD));

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.temp").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.format("%.0f", currentTemp) + "\u00B0C").withStyle(ChatFormatting.GRAY)));

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.flow").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.format("%.0f", flowPercentage) + "%").withStyle(ChatFormatting.GOLD)));

        String fluidKey = "createbeyondlimits.thermal.goggles.fluid_none";
        if (activeFluid == Fluids.LAVA) fluidKey = "createbeyondlimits.thermal.goggles.fluid_lava";
        else if (activeFluid == Fluids.WATER) fluidKey = "createbeyondlimits.thermal.goggles.fluid_water";

        tooltip.add(Component.literal("      ")
                .append(Component.translatable("createbeyondlimits.thermal.goggles.fluid").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(Component.translatable(fluidKey).withStyle(ChatFormatting.AQUA)));

        if (currentTemp > BURN_THRESHOLD) {
            tooltip.add(Component.literal("      ")
                    .append(Component.translatable("createbeyondlimits.thermal.goggles.warning").withStyle(ChatFormatting.RED)));
        }
    }
}
