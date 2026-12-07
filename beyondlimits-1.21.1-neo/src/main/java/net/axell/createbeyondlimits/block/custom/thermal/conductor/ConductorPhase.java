package net.axell.createbeyondlimits.block.custom.thermal.conductor;

import net.minecraft.util.StringRepresentable;

public enum ConductorPhase implements StringRepresentable {
    IDLE("idle"),
    HEAT_1("heat_1"),
    HEAT_2("heat_2"),
    HEAT_3("heat_3"),
    SUPERHEAT("superheat");

    private final String name;

    ConductorPhase(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}
