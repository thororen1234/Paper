package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockReed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockReed/tick(IBlockData, World, BlockPosition, Random)/i", """
                    if (world.paperConfig.fixZeroTickInstantGrowFarms && !randomTick) return; // Paper - fix MC-113809
        """);
        source.replace("before BlockReed/tick(IBlockData, World, BlockPosition, Random)/less_than", "before BlockReed/tick(IBlockData, World, BlockPosition, Random)/j", """
                        if (i < world.paperConfig.reedMaxHeight) { // Paper - Configurable growth height
        """);
        source.replace("before BlockReed/tick(IBlockData, World, BlockPosition, Random)/if [4/4]", "after BlockReed/tick(IBlockData, World, BlockPosition, Random)/call getBlockData", """
                        if (j >= (byte) range(3, ((100.0F / world.spigotConfig.caneModifier) * 15) + 0.5F, 15)) { // Spigot
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, blockposition.up(), this.getBlockData()); // CraftBukkit
        """);
    }
}
