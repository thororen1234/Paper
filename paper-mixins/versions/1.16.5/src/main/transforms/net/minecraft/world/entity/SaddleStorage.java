package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaddleStorage implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SaddleStorage/a(NBTTagCompound)", """
            // CraftBukkit add setBoostTicks(int)
            public void setBoostTicks(int ticks) {
                this.boosting = true;
                this.currentBoostTicks = 0;
                this.boostTicks = ticks;
                this.dataWatcher.set(this.dataWatcherBoostTicks, this.boostTicks);
            }
            // CraftBukkit end

        """);
    }
}
