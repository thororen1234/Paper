package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/minX", """
            // Spigot start
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.SpigotTimings.getBlockTiming(this);
                }
                return timing;
            }
            // Spigot end

        """);
        source.replace("tail Block/onPlace(World, BlockPosition, IBlockData)", "head Block/onPlace(World, BlockPosition, IBlockData)", """
            public void onPlace(World world, BlockPosition blockposition, IBlockData iblockdata) {
                org.spigotmc.AsyncCatcher.catchOp( "block onPlace"); // Spigot
            }
        """);
        source.replace("tail Block/remove(World, BlockPosition, IBlockData)", "head Block/remove(World, BlockPosition, IBlockData)", """
            public void remove(World world, BlockPosition blockposition, IBlockData iblockdata) {
                org.spigotmc.AsyncCatcher.catchOp( "block remove"); // Spigot
            }
        """);
        source.replace("after Block/dropNaturally(World, BlockPosition, IBlockData, float, int)/k", "before Block/dropNaturally(World, BlockPosition, IBlockData, float, int)/item", """
                        // CraftBukkit - <= to < to allow for plugins to completely disable block drops from explosions
                        if (world.random.nextFloat() < f) {
        """);
        source.replace("after Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity)/call getId", "before Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity)/call I", """
                entityhuman.applyExhaustion(world.paperSpigotConfig.blockBreakExhaustion); // PaperSpigot - Configurable block break exhaustion
        """);
        source.insert("tail Block", """

            // CraftBukkit start
            public int getExpDrop(World world, IBlockData data, int enchantmentLevel) {
                return 0;
            }
            // CraftBukkit end

            // Spigot start
            public static float range(float min, float value, float max) {
                if (value < min) {
                    return min;
                }
                if (value > max) {
                    return max;
                }
                return value;
            }
            // Spigot end
        """);
    }
}
