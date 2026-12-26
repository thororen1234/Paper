package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseDonkey implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityHorseDonkey/createChild(EntityAgeable)", "after EntityHorseDonkey/createChild(EntityAgeable)/object", """
                Object object = entityageable instanceof EntityHorse ? EntityTypes.MULE.create(world) : EntityTypes.DONKEY.create(world); // Paper
        """);
    }
}
