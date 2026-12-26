package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldUpgrader implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WorldUpgrader/i()/return", "after WorldUpgrader/i()/nbttagcompound1", """
                                        }, nbttagcompound, chunkcoordintpair, null); // CraftBukkit
        """);
    }
}
