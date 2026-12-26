package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockChest/j(World, BlockPosition)", """
                // Paper start - Option ti dsiable chest cat detection
                if (world.paperConfig.disableChestCatDetection) {
                    return false;
                }
                // Paper end
        """);
    }
}
