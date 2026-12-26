package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCocoa implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        //? if >= 1.10.2 {
        source.replace("after BlockCocoa/b(World, BlockPosition, IBlockData, Random)/call f", "before BlockCocoa/b(World, BlockPosition, IBlockData, Random)/i", """
                } else if (world.random.nextInt(Math.max(1, (int) (100.0F / world.spigotConfig.cocoaModifier) * 5)) == 0) { // Spigot
        """);
        //?}
        source.replace("BlockCocoa/b(World, BlockPosition, IBlockData, Random)/plus", """
                        // CraftBukkit start
                        IBlockData data = iblockdata.set(AGE, Integer.valueOf(i + 1));
                        CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                        // CraftBukkit end
        """);
        source.replace("head BlockCocoa/b(World, Random, BlockPosition, IBlockData)", "tail BlockCocoa/b(World, Random, BlockPosition, IBlockData)", """
                // CraftBukkit start
                IBlockData data = iblockdata.set(AGE, Integer.valueOf(((Integer) iblockdata.get(AGE)).intValue() + 1));
                CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                // CraftBukkit end
        """);
    }
}
