package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBasedSteering implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBasedSteering/tickBoost()", """
            // CraftBukkit start
            public void boost(final int boostTime) {
                this.boosting = true;
                this.boostTime = 0;
                this.entityData.set(this.boostTimeAccessor, boostTime);
            }
            // CraftBukkit end

        """);
    }
}
