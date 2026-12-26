package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access phys", """

        // CraftBukkit start
        import net.minecraft.server.level.WorldServer;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.block.data.CraftBlockData;
        import org.bukkit.event.block.BlockCanBuildEvent;
        // CraftBukkit end
        """);
        source.insert("after ItemBlock/a(BlockActionContext)/call c", """
                        // CraftBukkit start - special case for handling block placement with water lilies
                        org.bukkit.block.BlockState blockstate = null;
                        if (this instanceof ItemWaterLily) {
                            blockstate = org.bukkit.craftbukkit.block.CraftBlockState.getBlockState(blockactioncontext1.getWorld(), blockactioncontext1.getClickPosition());
                        }
                        // CraftBukkit end
        """);
        source.insert("before ItemBlock/a(BlockActionContext)/instance_of", """
                                // CraftBukkit start
                                if (blockstate != null) {
                                    org.bukkit.event.block.BlockPlaceEvent placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent((WorldServer) world, entityhuman, blockactioncontext1.getHand(), blockstate, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                                    if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                                        blockstate.update(true, false);
                                        return EnumInteractionResult.FAIL;
                                    }
                                }
                                // CraftBukkit end
        """);
        source.replace("before ItemBlock/a(BlockActionContext)/plus", "before ItemBlock/a(BlockActionContext)/int_literal", """
                            // world.playSound(entityhuman, blockposition, this.a(iblockdata1), SoundCategory.BLOCKS, (soundeffecttype.getVolume() + 1.0F) / 2.0F, soundeffecttype.getPitch() * 0.8F);
                            if ((entityhuman == null || !entityhuman.abilities.canInstantlyBuild) && itemstack != ItemStack.b) { // CraftBukkit
        """);
        source.insert("after ItemBlock/a(BlockPosition, World, ItemStack, IBlockData)/string_literal", """
                    // CraftBukkit start
                    iblockdata1 = getBlockState(iblockdata1, nbttagcompound1);
                }

                if (iblockdata1 != iblockdata) {
                    world.setTypeAndData(blockposition, iblockdata1, 2);
                }

                return iblockdata1;
            }

            public static IBlockData getBlockState(IBlockData iblockdata, NBTTagCompound nbttagcompound1) {
                IBlockData iblockdata1 = iblockdata;
                {
                    // CraftBukkit end
        """);
        source.replace("after ItemBlock/a(BlockPosition, World, ItemStack, IBlockData)/if [1/3]", "before ItemBlock/a(BlockPosition, World, ItemStack, IBlockData)/return", "");
        source.insert("after ItemBlock/b(BlockActionContext, IBlockData)/equal_to", """
                // CraftBukkit start - store default return
                World world = blockactioncontext.getWorld(); // Paper
                boolean defaultReturn = (!this.isCheckCollisions() || iblockdata.canPlace(blockactioncontext.getWorld(), blockactioncontext.getClickPosition())) && world.checkEntityCollision(iblockdata, entityhuman, voxelshapecollision, blockactioncontext.getClickPosition(), true); // Paper
                org.bukkit.entity.Player player = (blockactioncontext.getEntity() instanceof EntityPlayer) ? (org.bukkit.entity.Player) blockactioncontext.getEntity().getBukkitEntity() : null;
        """);
        source.replace("before ItemBlock/b(BlockActionContext, IBlockData)/return", "tail ItemBlock/b(BlockActionContext, IBlockData)", """
                BlockCanBuildEvent event = new BlockCanBuildEvent(CraftBlock.at(blockactioncontext.getWorld(), blockactioncontext.getClickPosition()), player, CraftBlockData.fromData(iblockdata), defaultReturn);
                blockactioncontext.getWorld().getServer().getPluginManager().callEvent(event);

                return event.isBuildable();
                // CraftBukkit end
        """);
        source.replace("ItemBlock/a(World, EntityHuman, BlockPosition, ItemStack)/conditional_or", """
                            if (!world.isClientSide && tileentity.isFilteredNBT() && (entityhuman == null || !(entityhuman.isCreativeAndOp() || (entityhuman.abilities.canInstantlyBuild && entityhuman.getBukkitEntity().hasPermission("minecraft.nbt.place"))))) { // Spigot - add permission
        """);
    }
}
