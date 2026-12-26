package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail BlockShulkerBox/dropNaturally(IBlockData, World, BlockPosition, float, int)", "head BlockShulkerBox/dropNaturally(IBlockData, World, BlockPosition, float, int)", """
            // CraftBukkit start - override to prevent duplication when dropping
            @Override
            public void dropNaturally(IBlockData iblockdata, World world, BlockPosition blockposition, float f, int i) {
                if (true) {
                    TileEntity tileentity = world.getTileEntity(blockposition);

                    if (tileentity instanceof TileEntityShulkerBox) {
                        TileEntityShulkerBox tileentityshulkerbox = (TileEntityShulkerBox) tileentity;

                        if (!tileentityshulkerbox.s() && tileentityshulkerbox.G()) {
                            ItemStack itemstack = new ItemStack(this);

                            itemstack.getOrCreateTag().set("BlockEntityTag", ((TileEntityShulkerBox) tileentity).g(new NBTTagCompound()));
                            if (tileentityshulkerbox.hasCustomName()) {
                                itemstack.a(tileentityshulkerbox.getCustomName());
                                tileentityshulkerbox.setCustomName((IChatBaseComponent) null);
                            }

                            a(world, blockposition, itemstack);
                            tileentityshulkerbox.clear(); // Paper - This was intended to be called in Vanilla (is checked in the if statement above if has been called) - Fixes dupe issues
                        }
                    }
                    world.updateAdjacentComparators(blockposition, iblockdata.getBlock());
                }
            }
            // CraftBukkit end
        """);
        source.replace("BlockShulkerBox/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/instance_of", """
                    if (false && tileentity instanceof TileEntityShulkerBox) { // CraftBukkit - moved up
        """);
        source.replace("BlockShulkerBox/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/call updateAdjacentComparators", "");
        source.insert("after BlockShulkerBox/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/if [2/4]", """
                    world.updateAdjacentComparators(blockposition, iblockdata.getBlock()); // CraftBukkit - moved down
        """);
    }
}
