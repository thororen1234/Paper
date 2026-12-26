package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCrops implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.11.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after BlockCrops/b(World, BlockPosition, IBlockData, Random)/call b", "before BlockCrops/b(World, BlockPosition, IBlockData, Random)/i", """
                if (world.isLightLevel(blockposition.up(), 9)) { // Paper
        """);
        source.replace("before BlockCrops/b(World, BlockPosition, IBlockData, Random)/divide", "after BlockCrops/b(World, BlockPosition, IBlockData, Random)/call setAge", """
                        if (random.nextInt((int) ((100.0F / world.spigotConfig.wheatModifier) * (25.0F / f)) + 1) == 0) { // Spigot
                            // CraftBukkit start
                            IBlockData data = this.setAge(i + 1);
                            CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                            // CraftBukkit end
        """);
        source.replace("before BlockCrops/g(World, BlockPosition, IBlockData)/call setAge", "tail BlockCrops/g(World, BlockPosition, IBlockData)", """
                // CraftBukkit start
                IBlockData data = this.setAge(i);
                CraftEventFactory.handleBlockGrowEvent(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this, toLegacyData(data));
                // CraftBukkit end
        """);
    }
}
