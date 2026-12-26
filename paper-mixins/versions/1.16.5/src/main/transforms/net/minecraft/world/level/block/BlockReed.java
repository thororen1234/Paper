package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockReed implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockReed/tick(IBlockData, WorldServer, BlockPosition, Random)/less_than", "before BlockReed/tick(IBlockData, WorldServer, BlockPosition, Random)/j", """
                        if (i < worldserver.paperConfig.reedMaxHeight) { // Paper - Configurable growth height
        """);
        source.replace("before BlockReed/tick(IBlockData, WorldServer, BlockPosition, Random)/equal_to", "after BlockReed/tick(IBlockData, WorldServer, BlockPosition, Random)/call getBlockData", """
                        if (j >= (byte) range(3, ((100.0F / worldserver.spigotConfig.caneModifier) * 15) + 0.5F, 15)) { // Spigot
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(worldserver, blockposition.up(), this.getBlockData()); // CraftBukkit
        """);
    }
}
