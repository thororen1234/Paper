package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/t", """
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
        source.insert("before Block/v", """
            public boolean randomTick = false; // Paper - fix MC-113809
        """);
        source.insert("before Block/b(IBlockData, GeneratorAccess, BlockPosition)", """
            public static IBlockData getValidBlockForPosition(IBlockData iblockdata, GeneratorAccess generatoraccess, BlockPosition blockposition) { return Block.b(iblockdata, generatoraccess, blockposition); } // Paper - OBFHELPER
        """);
        source.replace("head Block/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", "after Block/onPlace(IBlockData, World, BlockPosition, IBlockData, boolean)", """
            public void onPlace(IBlockData iblockdata, World world, BlockPosition blockposition, IBlockData iblockdata1, boolean flag) {
                org.spigotmc.AsyncCatcher.catchOp("block onPlace"); // Spigot
            }
        """);
        source.insert("before Block/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/if", """
                org.spigotmc.AsyncCatcher.catchOp("block remove"); // Spigot
        """);
        source.replace("head Block/getDrops(IBlockData, WorldServer, BlockPosition, TileEntity, Entity, ItemStack)", "after Block/getDrops(IBlockData, WorldServer, BlockPosition, TileEntity, Entity, ItemStack)/call set", """
                // CraftBukkit - make entity optional
                LootTableInfo.Builder loottableinfo_builder = (new LootTableInfo.Builder(worldserver)).a(worldserver.random).set(LootContextParameters.POSITION, blockposition).set(LootContextParameters.TOOL, itemstack).setOptional(LootContextParameters.THIS_ENTITY, entity).setOptional(LootContextParameters.BLOCK_ENTITY, tileentity);
        """);
        source.replace("after Block/c(IBlockData, World, BlockPosition)", "before Block/a(IBlockData, World, BlockPosition, TileEntity)", """
            public static void dropNaturally(IBlockData iblockdata, World world, BlockPosition blockposition, @Nullable TileEntity tileentity) { a(iblockdata, world, blockposition, tileentity); }
        """);
        source.replace("Block/a(World, BlockPosition, ItemStack)/call addEntity", """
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
        source.insert("before Block/EnumRandomOffset", """
            // CraftBukkit start
            public int getExpDrop(IBlockData iblockdata, World world, BlockPosition blockposition, ItemStack itemstack) {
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
