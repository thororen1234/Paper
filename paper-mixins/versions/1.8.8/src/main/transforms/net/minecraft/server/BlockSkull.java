package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSkull implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Random", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
        // CraftBukkit end
        """);
        source.insert("after BlockSkull/getDropData(World, BlockPosition)", """
        \s\s\s\s
            // CraftBukkit start - Special case dropping so we can get info from the tile entity
            @Override
            public void dropNaturally(World world, BlockPosition blockposition, IBlockData iblockdata, float f, int i) {
                if (world.random.nextFloat() < f) {
                    ItemStack itemstack = new ItemStack(Items.SKULL, 1, this.getDropData(world, blockposition));
                    TileEntitySkull tileentityskull = (TileEntitySkull) world.getTileEntity(blockposition);
        """);
        source.replace("tail BlockSkull/dropNaturally(World, BlockPosition, IBlockData, float, int)", "head BlockSkull/dropNaturally(World, BlockPosition, IBlockData, float, int)", """
                    if (tileentityskull.getSkullType() == 3 && tileentityskull.getGameProfile() != null) {
                        itemstack.setTag(new NBTTagCompound());
                        NBTTagCompound nbttagcompound = new NBTTagCompound();

                        GameProfileSerializer.serialize(nbttagcompound, tileentityskull.getGameProfile());
                        itemstack.getTag().set("SkullOwner", nbttagcompound);
                    }

                    a(world, blockposition, itemstack);
                }
            }
            // CraftBukkit end
        """);
        source.replace("BlockSkull/remove(World, BlockPosition, IBlockData)/call get", """
                    // CraftBukkit start - Drop item in code above, not here
                    // if (!((Boolean) iblockdata.get(BlockSkull.NODROP)).booleanValue()) {
                    if (false) {
                        // CraftBukkit end
        """);
        source.insert("head BlockSkull/a(World, BlockPosition, TileEntitySkull)", """
                if (world.captureBlockStates) return; // CraftBukkit
        """);
        source.insert("before BlockSkull/a(World, BlockPosition, TileEntitySkull)/i", """
                        // CraftBukkit start - Use BlockStateListPopulator
                        BlockStateListPopulator blockList = new BlockStateListPopulator(world.getWorld());
        """);
        source.replace("BlockSkull/a(World, BlockPosition, TileEntitySkull)/call set", """
                            // CraftBukkit start
                            // world.setTypeAndData(shapedetectorblock.getPosition(), shapedetectorblock.a().set(BlockSkull.NODROP, Boolean.valueOf(true)), 2);
                            BlockPosition pos = shapedetectorblock.getPosition();
                            IBlockData data = shapedetectorblock.a().set(BlockSkull.NODROP, Boolean.valueOf(true));
                            blockList.setTypeAndData(pos.getX(), pos.getY(), pos.getZ(), data.getBlock(), data.getBlock().toLegacyData(data), 2);
                            // CraftBukkit end
        """);
        source.replace("BlockSkull/a(World, BlockPosition, TileEntitySkull)/call getBlockData", """
                                // CraftBukkit start
                                // world.setTypeAndData(shapedetectorblock1.getPosition(), Blocks.AIR.getBlockData(), 2);
                                BlockPosition pos = shapedetectorblock1.getPosition();
                                blockList.setTypeAndData(pos.getX(), pos.getY(), pos.getZ(), Blocks.AIR, 0, 2);
                                // CraftBukkit end
        """);
        source.insert("before BlockSkull/a(World, BlockPosition, TileEntitySkull)/while_loop", """
                        // CraftBukkit start
                        if (world.addEntity(entitywither, SpawnReason.BUILD_WITHER)) {
                            blockList.updateList();
        \s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s\s
        """);
        source.replace("after BlockSkull/a(World, BlockPosition, TileEntitySkull)/while_loop", "after BlockSkull/a(World, BlockPosition, TileEntitySkull)/call addEntity", "");
        source.insert("after BlockSkull/a(World, BlockPosition, TileEntitySkull)/block [9/10]", """
                        } // CraftBukkit end
        """);
    }
}
