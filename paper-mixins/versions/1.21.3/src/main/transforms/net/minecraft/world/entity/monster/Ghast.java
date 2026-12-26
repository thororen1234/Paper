package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Ghast implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Ghast/shouldDespawnInPeaceful()", """
            // Paper start
            public void setExplosionPower(int explosionPower) {
                this.explosionPower = explosionPower;
            }
            // Paper end

        """);
    }
}
