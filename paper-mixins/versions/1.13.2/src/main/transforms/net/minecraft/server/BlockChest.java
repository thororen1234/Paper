package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockChest/getInventory(IBlockData, World, BlockPosition, boolean)/call k", "after BlockChest/getInventory(IBlockData, World, BlockPosition, boolean)/iblockdata1", """
                        // Paper start - don't load chunks if the other side of the chest is in unloaded chunk
                        final IBlockData iblockdata1 = world.getTypeIfLoaded(blockposition1); // Paper
                        if (iblockdata1 ==  null) {
                            return null;
                        }
                        // Paper end
        """);
        source.insert("head BlockChest/b(World, BlockPosition)", """
                // Paper start - Option to disable chest cat detection
                if (world.paperConfig.disableChestCatDetection) {
                    return false;
                }
                // Paper end
        """);
    }
}
