package io.papermc.paper.transforms.net.minecraft.world.entity.animal.equine;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SkeletonHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SkeletonHorse/aiStep()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
