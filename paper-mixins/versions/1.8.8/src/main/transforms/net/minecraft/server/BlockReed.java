package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockReed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockReed/b(World, BlockPosition, IBlockData, Random)/less_than", "before BlockReed/b(World, BlockPosition, IBlockData, Random)/j", """
                        if (i < world.paperSpigotConfig.reedMaxHeight) { // PaperSpigot - Configurable max growth height for reed blocks) {
        """);
        source.replace("before BlockReed/b(World, BlockPosition, IBlockData, Random)/if [4/4]", "after BlockReed/b(World, BlockPosition, IBlockData, Random)/call getBlockData", """
                            if (j >= (byte) range(3, (world.growthOdds / world.spigotConfig.caneModifier * 15) + 0.5F, 15)) { // Spigot
                                // CraftBukkit start
                                // world.setTypeUpdate(blockposition.up(), this.getBlockData()); // CraftBukkit
                                BlockPosition upPos = blockposition.up();
                                org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, upPos.getX(), upPos.getY(), upPos.getZ(), this, 0);
        """);
        source.insert("tail BlockReed/b(World, BlockPosition, IBlockData, Random)/block [6/7]", """
                                // CraftBukkit end
        """);
    }
}
