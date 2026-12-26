package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorse implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityHorse/createChild(EntityAgeable)/instance_of", "after EntityHorse/createChild(EntityAgeable)/new EntityHorseMule", """
                    object = EntityTypes.MULE.create(world); // Paper
        """);
        source.replace("before EntityHorse/createChild(EntityAgeable)/new EntityHorse", "before EntityHorse/createChild(EntityAgeable)/i", """
                    object = EntityTypes.HORSE.create(world); // Paper
        """);
    }
}
