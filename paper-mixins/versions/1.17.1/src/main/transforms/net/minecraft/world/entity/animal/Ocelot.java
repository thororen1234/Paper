package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ocelot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Ocelot/removeWhenFarAway(double)/block", "tail Ocelot/removeWhenFarAway(double)", """
                return !this.isTrusting() && !this.hasCustomName() && !this.isLeashed() /*&& this.ticksLived > 2400*/; // CraftBukkit // Paper - honor name and leash
        """);
    }
}
