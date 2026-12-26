package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFluidInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntityFluidInteraction/update(Entity, boolean)/call accumulate", """
                                        // CraftBukkit start - store last lava contact location
                                        if (fluidState.is(net.minecraft.tags.FluidTags.LAVA)) {
                                            entity.lastLavaContact = mutablePos.immutable();
                                        }
                                        // CraftBukkit end - store last lava contact location
        """);
    }
}
