package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockSkullAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail BlockSkullAbstract/dropNaturally(IBlockData, World, BlockPosition, float, int)", "head BlockSkullAbstract/dropNaturally(IBlockData, World, BlockPosition, float, int)", """
            // CraftBukkit start - Special case dropping so we can get info from the tile entity
            @Override
            public void dropNaturally(IBlockData iblockdata, World world, BlockPosition blockposition, float f, int i) {
                if (world.random.nextFloat() < f) {
                    TileEntity tileentity = world.getTileEntity(blockposition);

                    if (tileentity instanceof TileEntitySkull) {
                        TileEntitySkull tileentityskull = (TileEntitySkull) tileentity;

                        if (tileentityskull.shouldDrop()) {
                            ItemStack itemstack = this.a((IBlockAccess) world, blockposition, iblockdata);
                            Block block = tileentityskull.getBlock().getBlock();

                            if ((block == Blocks.PLAYER_HEAD || block == Blocks.PLAYER_WALL_HEAD) && tileentityskull.getGameProfile() != null) {
                                NBTTagCompound nbttagcompound = new NBTTagCompound();

                                GameProfileSerializer.serialize(nbttagcompound, tileentityskull.getGameProfile());
                                itemstack.getOrCreateTag().set("SkullOwner", nbttagcompound);
                            }

                            a(world, blockposition, itemstack);
                        }
                    }
                }
            }
            // CraftBukkit end
        """);
        source.replace("BlockSkullAbstract/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/instance_of", """
                    if (false && tileentity instanceof TileEntitySkull) { // CraftBukkit - Drop item in code above, not here
        """);
    }
}
