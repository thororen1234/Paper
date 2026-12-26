package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Block/name", """
            // Paper start
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getBlockTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
        source.replace("head Block/getId(Block)", "tail Block/getId(Block)", """
                return Block.REGISTRY.a(block); // CraftBukkit - decompile error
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
        source.replace("before Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity, ItemStack)/float_literal", "before Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity, ItemStack)/call o", """
                entityhuman.applyExhaustion(world.paperConfig.blockBreakExhaustion); // Paper - Configurable block break exhaustion
        """);
        source.replace("after Block/x()/i", "after Block/x()/j", """
                            int j = Block.REGISTRY.a(block16) << 4 | i; // CraftBukkit - decompile error
        """);
        source.replace("Block/x()/k", """
                            int k = Block.REGISTRY.a(block16) << 4 | block16.toLegacyData(iblockdata); // CraftBukkit - decompile error
        """);
        source.insert("before Block/a(int, MinecraftKey, Block)", """
            // CraftBukkit start
            public int getExpDrop(World world, IBlockData data, int enchantmentLevel) {
                return 0;
            }
            // CraftBukkit end

        """);
        source.insert("tail Block", """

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
