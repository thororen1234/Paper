package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockChest implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockChest/a(World, BlockPosition, boolean)/call shift", "after BlockChest/a(World, BlockPosition, boolean)/call getType", """
                            // Paper start - don't load chunks if the other side of the chest is in unloaded chunk
                            final IBlockData type = world.getTypeIfLoaded(blockposition1); // Paper
                            if (type ==  null) {
                                continue;
                            }
                            Block block = type.getBlock();
                            // Paper end
        """);
        //? if >= 1.12.2 {
        source.replace("after BlockChest/a(World, BlockPosition, boolean)/equal_to", "head BlockChest/a(World, BlockPosition, boolean)/block [8/11]", """
                                if (!flag && this.e(world, blockposition1)) { // Paper - check for allowBlocked flag - MC-99321
        """);
        //?}
        source.insert("head BlockChest/j(World, BlockPosition)", """
                // Paper start - Option ti dsiable chest cat detection
                if (world.paperConfig.disableChestCatDetection) {
                    return false;
                }
                // Paper end
        """);
    }
}
