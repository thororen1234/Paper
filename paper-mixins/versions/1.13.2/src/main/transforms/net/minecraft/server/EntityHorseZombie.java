package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityHorseZombie implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityHorseZombie/createChild(EntityAgeable)/block", "tail EntityHorseZombie/createChild(EntityAgeable)", """
                return EntityTypes.ZOMBIE_HORSE.create(world); // Paper
        """);
    }
}
