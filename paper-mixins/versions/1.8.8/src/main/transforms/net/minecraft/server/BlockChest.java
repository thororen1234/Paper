package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockChest/p(World, BlockPosition)", """
                // PaperSpigot start - Option to disable chest's cat detection (Performance++)
                if (world.paperSpigotConfig.disableChestCatDetection) {
                    return false;
                }
                // PaperSpigot end
        """);
    }
}
