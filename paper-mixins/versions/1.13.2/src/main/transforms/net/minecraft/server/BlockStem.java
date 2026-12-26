package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockStem/a(IBlockData, World, BlockPosition, Random)/call up", "before BlockStem/a(IBlockData, World, BlockPosition, Random)/f", """
                if (world.isLightLevel(blockposition.up(), 9)) { // Paper
        """);
        source.replace("before BlockStem/a(IBlockData, World, BlockPosition, Random)/divide", "before BlockStem/a(IBlockData, World, BlockPosition, Random)/i", """
                    if (random.nextInt((int) ((100.0F / (this == Blocks.PUMPKIN_STEM ? world.spigotConfig.pumpkinModifier : world.spigotConfig.melonModifier)) * (25.0F / f)) + 1) == 0) { // Spigot
        """);
        source.replace("after BlockStem/a(IBlockData, World, BlockPosition, Random)/assignment", "after BlockStem/a(IBlockData, World, BlockPosition, Random)/call setTypeAndData", """
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition, iblockdata, 2); // CraftBukkit
        """);
        source.replace("after BlockStem/a(IBlockData, World, BlockPosition, Random)/call isAir", "before BlockStem/a(IBlockData, World, BlockPosition, Random)/call e", """
                                // CraftBukkit start
                                if (!CraftEventFactory.handleBlockGrowEvent(world, blockposition1, this.blockFruit.getBlockData())) {
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.replace("before BlockStem/b(World, Random, BlockPosition, IBlockData)/call setTypeAndData", "before BlockStem/b(World, Random, BlockPosition, IBlockData)/if", """
                CraftEventFactory.handleBlockGrowEvent(world, blockposition, iblockdata1, 2); // CraftBukkit
        """);
    }
}
