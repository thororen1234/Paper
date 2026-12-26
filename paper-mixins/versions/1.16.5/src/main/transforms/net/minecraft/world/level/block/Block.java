package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Block implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Block/name", """
            // Paper start
            public final boolean isDestroyable() {
                return com.destroystokyo.paper.PaperConfig.allowBlockPermanentBreakingExploits ||
                    this != Blocks.BEDROCK &&
                    this != Blocks.END_PORTAL_FRAME &&
                    this != Blocks.END_PORTAL &&
                    this != Blocks.END_GATEWAY &&
                    this != Blocks.COMMAND_BLOCK &&
                    this != Blocks.REPEATING_COMMAND_BLOCK &&
                    this != Blocks.CHAIN_COMMAND_BLOCK &&
                    this != Blocks.BARRIER &&
                    this != Blocks.STRUCTURE_BLOCK &&
                    this != Blocks.JIGSAW;
            }
            public co.aikar.timings.Timing timing;
            public co.aikar.timings.Timing getTiming() {
                if (timing == null) {
                    timing = co.aikar.timings.MinecraftTimings.getBlockTiming(this);
                }
                return timing;
            }
            // Paper end
        """);
        source.insert("before Block/a(IBlockData, GeneratorAccess, BlockPosition, TileEntity)", """
            public static void dropNaturally(IBlockData iblockdata, GeneratorAccess generatoraccess, BlockPosition blockposition, @Nullable TileEntity tileentity) { a(iblockdata, generatoraccess, blockposition, tileentity); }
        """);
        source.replace("before Block/a(World, BlockPosition, ItemStack)", "head Block/a(World, BlockPosition, ItemStack)", """
            public static void a(World world, BlockPosition blockposition, ItemStack itemstack) { dropItem(world, blockposition, itemstack); } public static void dropItem(World world, BlockPosition blockposition, ItemStack itemstack) { // Paper - OBFHELPER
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
        source.replace("before Block/dropExperience(WorldServer, BlockPosition, int)", "head Block/dropExperience(WorldServer, BlockPosition, int)", """
            public void dropExperience(WorldServer worldserver, BlockPosition blockposition, int i, net.minecraft.server.level.EntityPlayer player) { // Paper
        """);
        source.replace("Block/dropExperience(WorldServer, BlockPosition, int)/plus", """
                        worldserver.addEntity(new EntityExperienceOrb(worldserver, (double) blockposition.getX() + 0.5D, (double) blockposition.getY() + 0.5D, (double) blockposition.getZ() + 0.5D, j, org.bukkit.entity.ExperienceOrb.SpawnReason.BLOCK_BREAK, player)); // Paper
        """);
        source.replace("after Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity, ItemStack)/call b", "after Block/a(World, EntityHuman, BlockPosition, IBlockData, TileEntity, ItemStack)/float_literal", """
                entityhuman.applyExhaustion(0.005F, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.BLOCK_MINED); // CraftBukkit - EntityExhaustionEvent
        """);
        source.insert("before Block/i()", """
            public String getOrCreateDescriptionId() { return i(); } // Paper - OBFHELPER
        """);
        source.insert("before Block/a [2/2]", """
            // CraftBukkit start
            public int getExpDrop(IBlockData iblockdata, WorldServer worldserver, BlockPosition blockposition, ItemStack itemstack) {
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
