package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockKelp implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BlockKelp/a(IBlockData, World, BlockPosition, Random)/call a", """
                        org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition1, (IBlockData) iblockdata.a((IBlockState) BlockKelp.a)); // CraftBukkit
        """);
    }
}
