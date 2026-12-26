package io.papermc.paper.transforms.net.minecraft.world.entity.animal.axolotl;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Axolotl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Axolotl/setFromBucket(boolean)/call set", "tail Axolotl/setFromBucket(boolean)", """
                this.setPersistenceRequired(fromBucket || this.isPersistenceRequired()); // CraftBukkit - SPIGOT-4106 update persistence // Paper - actually set as persistent
        """);
    }
}
