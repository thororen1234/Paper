package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """
        import java.util.Collections; // Paper
        """);
        source.insert("before Block/l", """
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
        source.replace("Block/a(IBlockData, IBlockData, World, BlockPosition)/d0", """
                    double d0 = VoxelShapes.a(EnumDirection.EnumAxis.Y, entity.getBoundingBox().d(0.0D, 1.0D, 0.0D), Collections.singletonList(voxelshape), -1.0D); // Paper
        """);
        source.insert("before Block/b(IBlockData, GeneratorAccess, BlockPosition)", """
            public static IBlockData getValidBlockForPosition(IBlockData iblockdata, GeneratorAccess generatoraccess, BlockPosition blockposition) { return Block.b(iblockdata, generatoraccess, blockposition); } // Paper - OBFHELPER
        """);
        source.replace("head Block/onPlace(IBlockData, World, BlockPosition, IBlockData)", "after Block/onPlace(IBlockData, World, BlockPosition, IBlockData)", """
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1) {
                org.spigotmc.AsyncCatcher.catchOp( "block onPlace"); // Spigot
            }
        """);
        source.replace("head Block/remove(IBlockData, World, BlockPosition, IBlockData, boolean)", "after Block/remove(IBlockData, World, BlockPosition, IBlockData, boolean)", """
            public void remove(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag) {
                org.spigotmc.AsyncCatcher.catchOp( "block remove"); // Spigot
            }
        """);
        source.replace("after Block/dropNaturally(IBlockData, World, BlockPosition, float, int)/k", "before Block/dropNaturally(IBlockData, World, BlockPosition, float, int)/item", """
                        // CraftBukkit - <= to < to allow for plugins to completely disable block drops from explosions
                        if (f >= 1.0F || world.random.nextFloat() < f) {
        """);
        source.replace("after Block/a(World, BlockPosition, ItemStack)/call n", "after Block/a(World, BlockPosition, ItemStack)/call addEntity", """
                    // CraftBukkit start
                    if (world.captureDrops != null) {
                        world.captureDrops.add(entityitem);
                    } else {
                        world.addEntity(entityitem);
                    }
                    // CraftBukkit end
        """);
        source.replace("before Block/dropExperience(World, BlockPosition, int)", "head Block/dropExperience(World, BlockPosition, int)", """
            protected void dropExperience(World world, BlockPosition blockposition, int i, EntityPlayer player) { // Paper
        """);
        source.replace("Block/dropExperience(World, BlockPosition, int)/plus", """
                        world.addEntity(new EntityExperienceOrb(world, (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, j, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, player)); // Paper
        """);
        source.insert("before Block/a(MinecraftKey, Block)", """
            // CraftBukkit start
            public int getExpDrop(IBlockData iblockdata, World world, BlockPosition blockposition, int enchantmentLevel) {
                return 0;
            }
            // CraftBukkit end

        """);
        source.replace("head Block/a(MinecraftKey, Block)", "tail Block/a(MinecraftKey, Block)", """
                IRegistry.BLOCK.a(minecraftkey, block); // CraftBukkit - decompile error
        """);
        source.insert("after Block/a(String, Block)", """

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
