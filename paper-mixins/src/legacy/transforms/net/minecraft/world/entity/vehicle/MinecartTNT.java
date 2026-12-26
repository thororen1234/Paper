package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before MinecartTNT/tick()/prefix_decrement",
            //?} else {
            /*"after MinecartTNT/tick()/greater_than",
            *///?}
            """
                    // Paper start - Configurable TNT height nerf
                    if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                        this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable TNT height nerf
        """);
    }
}
