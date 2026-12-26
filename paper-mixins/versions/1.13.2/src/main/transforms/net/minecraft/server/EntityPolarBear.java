package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPolarBear implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityPolarBear/createChild(EntityAgeable)", "tail EntityPolarBear/createChild(EntityAgeable)", """
                return EntityTypes.POLAR_BEAR.create(world); // Paper
        """);
    }
}
