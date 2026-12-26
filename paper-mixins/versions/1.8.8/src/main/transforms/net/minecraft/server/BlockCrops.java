package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCrops implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before BlockCrops/b(World, BlockPosition, IBlockData, Random)/divide", "after BlockCrops/b(World, BlockPosition, IBlockData, Random)/call set", """
                        if (random.nextInt((int) (world.growthOdds / world.spigotConfig.wheatModifier * (25.0F / f)) + 1) == 0) { // Spigot                    // CraftBukkit start
                            IBlockData data = iblockdata.set(AGE, Integer.valueOf(i + 1));
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                            // CraftBukkit end
        """);
        source.replace("before BlockCrops/g(World, BlockPosition, IBlockData)/call set", "tail BlockCrops/g(World, BlockPosition, IBlockData)", """
                // CraftBukkit start
                IBlockData data = iblockdata.set(AGE, Integer.valueOf(i));
                CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                // CraftBukkit end
        """);
    }
}
