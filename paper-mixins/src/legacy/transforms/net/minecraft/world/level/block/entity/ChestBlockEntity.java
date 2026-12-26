package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChestBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ChestBlockEntity/onlyOpCanSetNbt()/block", "tail ChestBlockEntity/onlyOpCanSetNbt()",
        //? if >= 1.20.4 {
            """
                return false; // Paper - Allow chests to be placed with NBT data
        """);
        //?} else {
        /*    """
                return false; // Paper
        """);
        *///?}
    }
}
