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
        //? if >= 1.12.2 {
        source.replace("after Block/a(World, BlockPosition, ItemStack)/call q", "after Block/a(World, BlockPosition, ItemStack)/call addEntity", """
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
        //?}
        source.replace("after Block/w()/i", "after Block/w()/j", """
                            int j = Block.REGISTRY.a(block16) << 4 | i; // CraftBukkit - decompile error
        """);
        source.replace("Block/w()/k", """
                            int k = Block.REGISTRY.a(block16) << 4 | block16.toLegacyData(iblockdata); // CraftBukkit - decompile error
        """);
        source.insert("after Block/w()", """

            // CraftBukkit start
            public int getExpDrop(World world, IBlockData data, int enchantmentLevel) {
                return 0;
            }
            // CraftBukkit end
        """);
        source.insert("before Block/EnumRandomOffset", """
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
