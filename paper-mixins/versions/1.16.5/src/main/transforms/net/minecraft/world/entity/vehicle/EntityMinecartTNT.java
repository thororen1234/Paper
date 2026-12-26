package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityMinecartTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityMinecartTNT/tick()/greater_than", """
                    // Paper start - Configurable TNT entity height nerf
                    if (this.world.paperConfig.entityTNTHeightNerf != 0 && this.locY() > this.world.paperConfig.entityTNTHeightNerf) {
                        this.die();
                        return;
                    }
                    // Paper end
        """);
    }
}
