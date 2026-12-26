package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.15.2 {
            "after WorldUpgrader/i()/return", "after WorldUpgrader/i()/nbttagcompound1",
            //?} else {
            /*"after WorldUpgrader/i()/return", "before WorldUpgrader/i()/flag2",
            *///?}
            """
                                        }, nbttagcompound, chunkcoordintpair, null); // CraftBukkit
        """);
    }
}
