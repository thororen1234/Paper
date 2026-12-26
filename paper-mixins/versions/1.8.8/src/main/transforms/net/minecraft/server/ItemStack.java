package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access util", """

        // CraftBukkit start
        import java.util.List;
        import java.util.Map;

        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.entity.Player;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end

        import org.github.paperspigot.PaperSpigotConfig; // PaperSpigot
        """);
        source.replace("after ItemStack/<init>(Item, int, int)/use i", "after ItemStack/<init>(Item, int, int)/if", """

                // CraftBukkit start - Pass to setData to do filtering
                this.setData(j);
                //this.damage = j;
                //if (this.damage < 0) {
                //    this.damage = 0;
                //}
                // CraftBukkit end
        """);
        source.insert("head ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumDirection, float, float, float)", """
                // CraftBukkit start - handle all block place event logic here
                int data = this.getData();
                int count = this.count;

                if (!(this.getItem() instanceof ItemBucket)) { // if not bucket
                    world.captureBlockStates = true;
                    // special case bonemeal
                    if (this.getItem() instanceof ItemDye && this.getData() == 15) {
                        Block block = world.getType(blockposition).getBlock();
                        if (block == Blocks.SAPLING || block instanceof BlockMushroom) {
                            world.captureTreeGeneration = true;
                        }
                    }
                }
        """);
        source.insert("after ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/flag", """
                int newData = this.getData();
                int newCount = this.count;
                this.count = count;
                this.setData(data);
                world.captureBlockStates = false;
                if (flag && world.captureTreeGeneration && world.capturedBlockStates.size() > 0) {
                    world.captureTreeGeneration = false;
                    Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    TreeType treeType = BlockSapling.treeType;
                    BlockSapling.treeType = null;
                    List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                    world.capturedBlockStates.clear();
                    StructureGrowEvent event = null;
                    if (treeType != null) {
                        boolean isBonemeal = getItem() == Items.DYE && data == 15;
                        event = new StructureGrowEvent(location, treeType, isBonemeal, (Player) entityhuman.getBukkitEntity(), blocks);
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event == null || !event.isCancelled()) {
                        // Change the stack to its new contents if it hasn't been tampered with.
                        if (this.count == count && this.getData() == data) {
                            this.setData(newData);
                            this.count = newCount;
                        }
                        for (BlockState blockstate : blocks) {
                            blockstate.update(true);
                        }
                    }

                    return flag;
                }
                world.captureTreeGeneration = false;
        """);
        source.replace("ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/call b", """
                    org.bukkit.event.block.BlockPlaceEvent placeEvent = null;
                    List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                    world.capturedBlockStates.clear();
                    if (blocks.size() > 1) {
                        placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockMultiPlaceEvent(world, entityhuman, blocks, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    } else if (blocks.size() == 1) {
                        placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(world, entityhuman, blocks.get(0), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    }

                    if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                        flag = false; // cancel placement
                        // revert back all captured blocks
                        for (BlockState blockstate : blocks) {
                            blockstate.update(true, false);
                        }
                    } else {
                        // Change the stack to its new contents if it hasn't been tampered with.
                        if (this.count == count && this.getData() == data) {
                            this.setData(newData);
                            this.count = newCount;
                        }
                        for (BlockState blockstate : blocks) {
                            int x = blockstate.getX();
                            int y = blockstate.getY();
                            int z = blockstate.getZ();
                            int updateFlag = ((CraftBlockState) blockstate).getFlag();
                            org.bukkit.Material mat = blockstate.getType();
                            Block oldBlock = CraftMagicNumbers.getBlock(mat);
                            BlockPosition newblockposition = new BlockPosition(x, y, z);
                            IBlockData block = world.getType(newblockposition);

                            if (!(block instanceof BlockContainer)) { // Containers get placed automatically
                                block.getBlock().onPlace(world, newblockposition, block);
                            }

                            world.notifyAndUpdatePhysics(newblockposition, null, oldBlock, block.getBlock(), updateFlag); // send null chunk as chunk.k() returns false by this point
                        }

                        for (Map.Entry<BlockPosition, TileEntity> e : world.capturedTileEntities.entrySet()) {
                            world.setTileEntity(e.getKey(), e.getValue());
                        }

                        // Special case juke boxes as they update their tile entity. Copied from ItemRecord.
                        if (this.getItem() instanceof ItemRecord) {
                            ((BlockJukeBox) Blocks.JUKEBOX).a(world, blockposition, world.getType(blockposition), this);
                            world.a((EntityHuman) null, 1005, blockposition, Item.getId(this.getItem()));
                            --this.count;
                            entityhuman.b(StatisticList.X);
                        }

                        if (this.getItem() == Items.SKULL) { // Special case skulls to allow wither spawns to be cancelled
                            BlockPosition bp = blockposition;
                            if (!world.getType(blockposition).getBlock().a(world, blockposition)) {
                                if (!world.getType(blockposition).getBlock().getMaterial().isBuildable()) {
                                    bp = null;
                                } else {
                                    bp = bp.shift(enumdirection);
                                }
                            }
                            if (bp != null) {
                                TileEntity te = world.getTileEntity(bp);
                                if (te instanceof TileEntitySkull) {
                                    Blocks.SKULL.a(world, bp, (TileEntitySkull) te);
                                }
                            }
                        }

                        entityhuman.b(StatisticList.USE_ITEM_COUNT[Item.getId(this.item)]);
                    }
        """);
        source.insert("after ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumDirection, float, float, float)/if", """
                world.capturedTileEntities.clear();
                world.capturedBlockStates.clear();
                // CraftBukkit end
        """);
        source.replace("ItemStack/save(NBTTagCompound)/call set", """
                    nbttagcompound.set("tag", this.tag.clone()); // CraftBukkit - make defensive copy, data is going to another thread
        """);
        source.insert("after ItemStack/c(NBTTagCompound)/call getByte", """
                /* CraftBukkit start - Route through setData for filtering
        """);
        source.insert("after ItemStack/c(NBTTagCompound)/if [2/4]", """
                */
                this.setData(nbttagcompound.getShort("Damage"));
                // CraftBukkit end
        """);
        source.replace("before ItemStack/c(NBTTagCompound)/call getCompound", "before ItemStack/c(NBTTagCompound)/not_equal_to", """
                    // CraftBukkit - make defensive copy as this data may be coming from the save thread
                    this.tag = (NBTTagCompound) nbttagcompound.getCompound("tag").clone();
        """);
        source.replace("head ItemStack/e()", "tail ItemStack/e()", """
                // Spigot Start
                if ( this.item.getMaxDurability() <= 0 )
                {
                    return false;
                }
                return ( !hasTag() ) || ( !getTag().getBoolean( "Unbreakable" ) );
                // Spigot End
        """);
        source.insert("head ItemStack/setData(int)", """
                // CraftBukkit start - Filter out data for items that shouldn't have it
                // The crafting system uses this value for a special purpose so we have to allow it
                if (i == 32767) {
                    this.damage = i;
                    return;
                }

                // Is this a block?
                // PaperSpigot start - Allow specific blocks to retain their data values
                int id = CraftMagicNumbers.getId(this.getItem());
                if (CraftMagicNumbers.getBlock(id) != Blocks.AIR) {
                    // If vanilla doesn't use data on it don't allow any
                    if ((PaperSpigotConfig.dataValueAllowedItems == null || !PaperSpigotConfig.dataValueAllowedItems.contains(id)) &&
                            (!(this.usesData() || this.getItem().usesDurability()))) {
                    // PaperSpigot end
                        i = 0;
                    }
                }

                // Filter invalid plant data
                if (CraftMagicNumbers.getBlock(CraftMagicNumbers.getId(this.getItem())) == Blocks.DOUBLE_PLANT && (i > 5 || i < 0)) {
                    i = 0;
                }
                // CraftBukkit end
        """);
        source.replace("before ItemStack/setData(int)/if", "after ItemStack/setData(int)/less_than", """
                if (this.damage < -1) { // CraftBukkit
        """);
        source.insert("head ItemStack/isDamaged(int, Random)", """
                return isDamaged(i, random, null);
            }

            public boolean isDamaged(int i, Random random, EntityLiving entityliving) {
                // Spigot end
        """);
        source.replace("after ItemStack/isDamaged(int, Random)/minus_assignment", "after ItemStack/isDamaged(int, Random)/less_than_equal", """
                        // Spigot start
                        if (entityliving instanceof EntityPlayer) {
                            org.bukkit.craftbukkit.inventory.CraftItemStack item = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this);
                            org.bukkit.event.player.PlayerItemDamageEvent event = new org.bukkit.event.player.PlayerItemDamageEvent((org.bukkit.entity.Player) entityliving.getBukkitEntity(), item, i);
                            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                            if (event.isCancelled()) return false;
                            i = event.getDamage();
                        }
                        // Spigot end
                        if (i <= 0 ) {
        """);
        source.replace("after ItemStack/damage(int, EntityLiving)/call e", "after ItemStack/damage(int, EntityLiving)/call bc", """
                        if (this.isDamaged(i, entityliving.bc(), entityliving)) { // Spigot
        """);
        source.insert("after ItemStack/damage(int, EntityLiving)/if [6/6]", """

                            // CraftBukkit start - Check for item breaking
                            if (this.count == 0 && entityliving instanceof EntityHuman) {
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemBreakEvent((EntityHuman) entityliving, this);
                            }
                            // CraftBukkit end
        """);
        source.insert("after ItemStack/equals(ItemStack, ItemStack)", """

            // Spigot Start
            public static boolean fastMatches(ItemStack itemstack, ItemStack itemstack1) {
                if (itemstack == null && itemstack1 == null) {
                    return true;
                }
                if (itemstack != null && itemstack1 != null) {
                    return itemstack.count == itemstack1.count && itemstack.item == itemstack1.item && itemstack.damage == itemstack1.damage;
                }
                return false;
            }
            // Spigot End
        """);
        source.insert("tail ItemStack/setItem(Item)", """
                this.setData(this.getData()); // CraftBukkit - Set data again to ensure it is filtered properly
        """);
    }
}
