package io.papermc.paper.transforms.net.minecraft.world.entity.animal.nautilus;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Nautilus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Nautilus/getMaxAirSupply()/return", """
                return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
        """);
        source.insert("after Nautilus/getMaxAirSupply()", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            @Override
            public int getDefaultMaxAirSupply() {
                return NAUTILUS_TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end
        """);
        source.replace("Nautilus/handleAirSupply(ServerLevel, int)/call setAirSupply [3/3]", """
                    this.setAirSupply(this.maxAirTicks); // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
        """);
    }
}
