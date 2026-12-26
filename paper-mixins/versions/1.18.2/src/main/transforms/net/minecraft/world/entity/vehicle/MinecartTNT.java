package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecartTNT/tick()/greater_than", """
                    // Paper start - Configurable TNT entity height nerf
                    if (this.level.paperConfig.entityTNTHeightNerf != 0 && this.getY() > this.level.paperConfig.entityTNTHeightNerf) {
                        this.discard();
                        return;
                    }
                    // Paper end
        """);
    }
}
