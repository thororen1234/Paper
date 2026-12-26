package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockGrass implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockGrass/a(WorldServer, Random, BlockPosition, IBlockData)/call canPlace", "after BlockGrass/a(WorldServer, Random, BlockPosition, IBlockData)/call setTypeAndData", """
                                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition2, iblockdata3, 3); // CraftBukkit
        """);
    }
}
