package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerOpenersCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ContainerOpenersCounter/decrementOpeners(Player, Level, BlockPos, BlockState)/i",
        //? if >= 1.20.4 {
            """
                if (this.openCount == 0) return; // Paper - Prevent ContainerOpenersCounter openCount from going negative
        """);
        //?} else {
        /*    """
                if (this.openCount == 0) return; // Paper
        """);
        *///?}
    }
}
