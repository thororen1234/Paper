package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBambooSapling implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockBambooSapling/a(World, BlockPosition)", "tail BlockBambooSapling/a(World, BlockPosition)", """
                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockSpreadEvent(world, blockposition, blockposition.up(), (IBlockData) Blocks.BAMBOO.getBlockData().set(BlockBamboo.e, BlockPropertyBambooSize.SMALL), 3); // CraftBukkit - BlockSpreadEvent
        """);
    }
}
