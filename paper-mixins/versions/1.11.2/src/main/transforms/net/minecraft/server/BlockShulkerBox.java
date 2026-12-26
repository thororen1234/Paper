package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockShulkerBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockShulkerBox/a", "after BlockShulkerBox/b", """
            public final EnumColor b; // PAIL: public, rename
        """);
        source.replace("tail BlockShulkerBox/dropNaturally(World, BlockPosition, IBlockData, float, int)", "head BlockShulkerBox/remove(World, BlockPosition, IBlockData)", """
            // CraftBukkit start - override to prevent duplication when dropping
            public void dropNaturally(World world, BlockPosition blockposition, IBlockData iblockdata, float f, int i) {
        """);
        source.insert("after BlockShulkerBox/remove(World, BlockPosition, IBlockData)/use a", """
                        tileentityshulkerbox.clear(); // Paper - This was intended to be called in Vanilla (is checked in the if statement above if has been called) - Fixes dupe issues
        """);
        source.insert("after BlockShulkerBox/remove(World, BlockPosition, IBlockData)/if [1/3]", """
            }
            // CraftBukkit end

            public void postPlace(World world, BlockPosition blockposition, IBlockData iblockdata, EntityLiving entityliving, ItemStack itemstack) {
                if (itemstack.hasName()) {
                    TileEntity tileentity = world.getTileEntity(blockposition);

                    if (tileentity instanceof TileEntityShulkerBox) {
                        ((TileEntityShulkerBox) tileentity).a(itemstack.getName());
                    }
                }

            }

            public void remove(World world, BlockPosition blockposition, IBlockData iblockdata) {
                TileEntity tileentity = world.getTileEntity(blockposition);

                if (false && tileentity instanceof TileEntityShulkerBox) { // CraftBukkit - moved up
                    TileEntityShulkerBox tileentityshulkerbox = (TileEntityShulkerBox) tileentity;

                    if (!tileentityshulkerbox.r() && tileentityshulkerbox.F()) {
                        ItemStack itemstack = new ItemStack(Item.getItemOf(this));
                        NBTTagCompound nbttagcompound = new NBTTagCompound();
                        NBTTagCompound nbttagcompound1 = new NBTTagCompound();

                        nbttagcompound.set("BlockEntityTag", ((TileEntityShulkerBox) tileentity).f(nbttagcompound1));
                        itemstack.setTag(nbttagcompound);
                        if (tileentityshulkerbox.hasCustomName()) {
                            itemstack.g(tileentityshulkerbox.getName());
                            tileentityshulkerbox.a("");
                        }

                        a(world, blockposition, itemstack);
                    }

                }
                world.updateAdjacentComparators(blockposition, iblockdata.getBlock()); // CraftBukkit - moved down
        """);
    }
}
