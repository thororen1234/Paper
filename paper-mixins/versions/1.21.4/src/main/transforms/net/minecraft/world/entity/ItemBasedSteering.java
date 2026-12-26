package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBasedSteering implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemBasedSteering/addAdditionalSaveData(CompoundTag)", """
            // CraftBukkit add setBoostTicks(int)
            public void setBoostTicks(int ticks) {
                this.boosting = true;
                this.boostTime = 0;
                this.entityData.set(this.boostTimeAccessor, ticks);
            }
            // CraftBukkit end

        """);
    }
}
