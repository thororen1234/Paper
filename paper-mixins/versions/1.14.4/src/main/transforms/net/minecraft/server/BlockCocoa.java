package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCocoa implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockCocoa/tick(IBlockData, World, BlockPosition, Random)/world", "before BlockCocoa/tick(IBlockData, World, BlockPosition, Random)/i", """
                if (world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.cocoaModifier) * 5)) == 0) { // Spigot
        """);
        source.replace("BlockCocoa/tick(IBlockData, World, BlockPosition, Random)/plus", """
                        CraftEventFactory.handleBlockGrowEvent(world, blockposition, (IBlockData) iblockdata.set(BlockCocoa.AGE, i + 1), 2); // CraftBukkkit
        """);
        source.replace("head BlockCocoa/b(World, Random, BlockPosition, IBlockData)/block", "tail BlockCocoa/b(World, Random, BlockPosition, IBlockData)", """
                CraftEventFactory.handleBlockGrowEvent(world, blockposition, (IBlockData) iblockdata.set(BlockCocoa.AGE, (Integer) iblockdata.get(BlockCocoa.AGE) + 1), 2); // CraftBukkit
        """);
    }
}
