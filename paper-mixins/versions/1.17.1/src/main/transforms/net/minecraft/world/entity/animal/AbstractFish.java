package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after AbstractFish/setFromBucket(boolean)/call set", "tail AbstractFish/setFromBucket(boolean)", """
                this.setPersistenceRequired(fromBucket || this.isPersistenceRequired()); // CraftBukkit - SPIGOT-4106 update persistence // Paper - actually set as persistent
        """);
    }
}
