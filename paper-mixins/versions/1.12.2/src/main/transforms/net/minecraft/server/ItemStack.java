package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        // CraftBukkit start
        import java.util.List;
        import java.util.Map;

        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.entity.Player;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end
        """);
        source.replace("after ItemStack/g", "before ItemStack/i", """
            private int damage; public void setDamage(int i) { this.damage = i; } // Paper - OBFHELPER
        """);
        source.insert("before ItemStack/<init>(Item, int, int)", """
            // CraftBukkit start
            // Paper start
            private static final java.util.Comparator<NBTTagCompound> enchantSorter = java.util.Comparator.comparingInt(o -> o.getShort("id"));
            private void processEnchantOrder(NBTTagCompound tag) {
                if (tag == null || !tag.hasKeyOfType("ench", 9)) {
                    return;
                }
                NBTTagList list = tag.getList("ench", 10);
                if (list.size() < 2) {
                    return;
                }
                try {
                    list.sort(enchantSorter); // Paper
                } catch (Exception ignored) {}
            }
            // Paper end

        """);
        source.insert("head ItemStack/<init>(Item, int, int)", """
                this(item, i, j, true);
            }

            public ItemStack(Item item, int i, int j, boolean convert) {
                // CraftBukkit end
        """);
        source.insert("before ItemStack/<init>(Item, int, int)/if", """
                // CraftBukkit start - Pass to setData to do filtering
                if (MinecraftServer.getServer() != null) {
                    this.setData(j);
                }
                if (convert) {
                    this.convertStack();
                }
                // CraftBukkit end
        """);
        source.replace("after ItemStack/<init>(Item, int, int)/less_than", "tail ItemStack/<init>(Item, int, int)/block [2/2]", """
                    // this.damage = 0; // CraftBukkit - remove this.
        """);
        source.insert("before ItemStack/F()", """
            // Called to run this stack through the data converter to handle older storage methods and serialized items
            public void convertStack() {
                if (MinecraftServer.getServer() != null) {
                    // Don't convert beds - both the old and new data values are valid
                    // Conversion would make getting white beds (data value 0) impossible
                    if (this.item == Items.BED) {
                        return;
                    }

                    NBTTagCompound savedStack = new NBTTagCompound();
                    this.save(savedStack);
                    MinecraftServer.getServer().dataConverterManager.a(DataConverterTypes.ITEM_INSTANCE, savedStack); // PAIL: convert
                    this.load(savedStack);
                }
            }

        """);
        source.insert("head ItemStack/F()", """
                if (this.g && this == ItemStack.a) throw new AssertionError("TRAP"); // CraftBukkit
        """);
        source.replace("before ItemStack/<init>(NBTTagCompound)", "after ItemStack/<init>(NBTTagCompound)/call b", """
            // CraftBukkit - break into own method
            public void load(NBTTagCompound nbttagcompound) {
                this.item = nbttagcompound.hasKeyOfType("id", 8) ? Item.b(nbttagcompound.getString("id")) : Item.getItemOf(Blocks.AIR); // Paper - fix NumberFormatException caused by attempting to read an EMPTY ItemStack
        """);
        source.replace("ItemStack/<init>(NBTTagCompound)/call max", """
                // CraftBukkit start - Route through setData for filtering
                // this.damage = Math.max(0, nbttagcompound.getShort("Damage"));
                this.setData(nbttagcompound.getShort("Damage"));
                // CraftBukkit end

        """);
        source.replace("after ItemStack/<init>(NBTTagCompound)/call hasKeyOfType", "before ItemStack/<init>(NBTTagCompound)/not_equal_to", """
                    // CraftBukkit start - make defensive copy as this data may be coming from the save thread
                    this.tag = (NBTTagCompound) nbttagcompound.getCompound("tag").clone();
                    processEnchantOrder(this.tag); // Paper
        """);
        source.replace("ItemStack/<init>(NBTTagCompound)/call a", """
                        this.item.a(this.tag);
                        // CraftBukkit end
        """);
        source.insert("after ItemStack/<init>(NBTTagCompound)/if [1/2]", """
            }
        """);
        source.insert("before ItemStack/<init>(NBTTagCompound)/call F", """
            public ItemStack(NBTTagCompound nbttagcompound) {
                this.load(nbttagcompound);
                // CraftBukkit end
        """);
        source.insert("before ItemStack/isEmpty()", """
            // Paper start - optimize isEmpty
            private static Item airItem;
        """);
        source.replace("head ItemStack/isEmpty()", "tail ItemStack/isEmpty()", """
                if (airItem == null) {
                    airItem = Item.REGISTRY.get(new MinecraftKey("air"));
                }
                return this == ItemStack.a || this.item == null || this.item == airItem || (this.count <= 0 || (this.damage < -32768 || this.damage > '\\uffff'));
        """);
        source.insert("after ItemStack/isEmpty()", """
            // Paper end
        """);
        source.insert("head ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)", """
                // CraftBukkit start - handle all block place event logic here
                int oldData = this.getData();
                int oldCount = this.getCount();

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
                world.captureDrops = new java.util.ArrayList<>(); // Paper - Don't drop items if block place is cancelled
        """);
        source.insert("after ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call a", """
                int newData = this.getData();
                int newCount = this.getCount();
                this.setCount(oldCount);
                this.setData(oldData);
                world.captureBlockStates = false;
                List<EntityItem> drops = world.captureDrops; // Paper - Don't drop items if block place is cancelled
                world.captureDrops = null; // Paper - Don't drop items if block place is cancelled
                if (enuminteractionresult == EnumInteractionResult.SUCCESS && world.captureTreeGeneration && world.capturedBlockStates.size() > 0) {
                    world.captureTreeGeneration = false;
                    Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    TreeType treeType = BlockSapling.treeType;
                    BlockSapling.treeType = null;
                    List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                    world.capturedBlockStates.clear();
                    StructureGrowEvent event = null;
                    if (treeType != null) {
                        boolean isBonemeal = getItem() == Items.DYE && oldData == 15;
                        event = new StructureGrowEvent(location, treeType, isBonemeal, (Player) entityhuman.getBukkitEntity(), blocks);
                        org.bukkit.Bukkit.getPluginManager().callEvent(event);
                    }
                    if (event == null || !event.isCancelled()) {
                        // Change the stack to its new contents if it hasn't been tampered with.
                        if (this.getCount() == oldCount && this.getData() == oldData) {
                            this.setData(newData);
                            this.setCount(newCount);
                        }
                        for (BlockState blockstate : blocks) {
                            blockstate.update(true);
                        }
                    }

                    return enuminteractionresult;
                }
                world.captureTreeGeneration = false;
        """);
        source.replace("ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/call b", """
                    org.bukkit.event.block.BlockPlaceEvent placeEvent = null;
                    List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                    world.capturedBlockStates.clear();
                    if (blocks.size() > 1) {
                        placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockMultiPlaceEvent(world, entityhuman, enumhand, blocks, blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    } else if (blocks.size() == 1) {
                        placeEvent = org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPlaceEvent(world, entityhuman, enumhand, blocks.get(0), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                    }

                    if (placeEvent != null && (placeEvent.isCancelled() || !placeEvent.canBuild())) {
                        enuminteractionresult = EnumInteractionResult.FAIL; // cancel placement
                        // PAIL: Remove this when MC-99075 fixed
                        placeEvent.getPlayer().updateInventory();

                        // Paper start
                        for (Map.Entry<BlockPosition, TileEntity> e : world.capturedTileEntities.entrySet()) {
                            if (e.getValue() instanceof TileEntityLootable) {
                                ((TileEntityLootable) e.getValue()).clearLootTable();
                            }
                        }
                        // Paper end

                        // revert back all captured blocks
                        for (BlockState blockstate : blocks) {
                            blockstate.update(true, false);
                        }
                    } else {
                        // Change the stack to its new contents if it hasn't been tampered with.
                        if (this.getCount() == oldCount && this.getData() == oldData) {
                            this.setData(newData);
                            this.setCount(newCount);
                        }
                        if (drops != null) drops.forEach(world::addEntity); // Paper - Don't drop items if block place is cancelled

                        for (Map.Entry<BlockPosition, TileEntity> e : world.capturedTileEntities.entrySet()) {
                            world.setTileEntity(e.getKey(), e.getValue());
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

                            if (!(block.getBlock() instanceof BlockTileEntity)) { // Containers get placed automatically
                                block.getBlock().onPlace(world, newblockposition, block);
                            }

                            world.notifyAndUpdatePhysics(newblockposition, null, oldBlock.getBlockData(), block, updateFlag); // send null chunk as chunk.k() returns false by this point
                        }

                        // Special case juke boxes as they update their tile entity. Copied from ItemRecord.
                        // PAIL: checkme on updates.
                        if (this.item instanceof ItemRecord) {
                            ((BlockJukeBox) Blocks.JUKEBOX).a(world, blockposition, world.getType(blockposition), this);
                            world.a((EntityHuman) null, 1010, blockposition, Item.getId(this.item));
                            this.subtract(1);
                            entityhuman.b(StatisticList.Z);
                        }

                        if (this.item == Items.SKULL) { // Special case skulls to allow wither spawns to be cancelled
                            BlockPosition bp = blockposition;
                            if (!world.getType(blockposition).getBlock().a(world, blockposition)) {
                                if (!world.getType(blockposition).getMaterial().isBuildable()) {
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

                        // SPIGOT-1288 - play sound stripped from ItemBlock
                        if (this.item instanceof ItemBlock) {
                            SoundEffectType soundeffecttype = ((ItemBlock) this.item).getBlock().getStepSound();
                            world.a(entityhuman, blockposition, soundeffecttype.e(), SoundCategory.BLOCKS, (soundeffecttype.a() + 1.0F) / 2.0F, soundeffecttype.b() * 0.8F);
                        }

                        entityhuman.b(StatisticList.b(this.item));
                    }
        """);
        source.insert("after ItemStack/placeItem(EntityHuman, World, BlockPosition, EnumHand, EnumDirection, float, float, float)/if", """
                world.capturedTileEntities.clear();
                world.capturedBlockStates.clear();
                // CraftBukkit end
        """);
        source.replace("ItemStack/save(NBTTagCompound)/call set", """
                    nbttagcompound.set("tag", this.tag.clone()); // CraftBukkit - make defensive copy, data is going to another thread
        """);
        source.insert("before ItemStack/h()", """
            public boolean hasDamage() { return h(); } // Paper OBFHELPER
        """);
        source.insert("before ItemStack/i()", """
            public int getDamage() { return i(); } // Paper OBFHELPER
        """);
        source.insert("head ItemStack/setData(int)", """
                // CraftBukkit start - Filter out data for items that shouldn't have it
                // The crafting system uses this value for a special purpose so we have to allow it
                if (i == 32767) {
                    this.damage = i;
                    return;
                }

                // Is this a block?
                if (CraftMagicNumbers.getBlock(CraftMagicNumbers.getId(this.getItem())) != Blocks.AIR) {
                    // If vanilla doesn't use data on it don't allow any
                    if (!(this.usesData() || this.getItem().usesDurability())) {
                        i = 0;
                    }
                }

                // Filter invalid plant data
                if (CraftMagicNumbers.getBlock(CraftMagicNumbers.getId(this.getItem())) == Blocks.DOUBLE_PLANT && (i > 5 || i < 0)) {
                    i = 0;
                }
                // CraftBukkit end
        """);
        source.replace("after ItemStack/setData(int)/less_than", "tail ItemStack/setData(int)/block [2/2]", """
                    // this.damage = 0; // CraftBukkit - remove this.
        """);
        source.replace("after ItemStack/setData(int)/if", "tail ItemStack/setData(int)", "");
        source.insert("after ItemStack/isDamaged(int, Random, EntityPlayer)/minus_assignment", """
                        // Spigot start
                        if (entityplayer != null) {
                            org.bukkit.craftbukkit.inventory.CraftItemStack item = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this);
                            org.bukkit.event.player.PlayerItemDamageEvent event = new org.bukkit.event.player.PlayerItemDamageEvent(entityplayer.getBukkitEntity(), item, i);
                            org.bukkit.Bukkit.getServer().getPluginManager().callEvent(event);
                            if (i != event.getDamage() || event.isCancelled()) {
                                event.getPlayer().updateInventory();
                            }
                            if (event.isCancelled()) return false;
                            i = event.getDamage();
                        }
                        // Spigot end
        """);
        source.insert("before ItemStack/damage(int, EntityLiving)/call subtract", """
                            // CraftBukkit start - Check for item breaking
                            if (this.count == 1 && entityliving instanceof EntityHuman) {
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemBreakEvent((EntityHuman) entityliving, this);
                            }
                            // CraftBukkit end
        """);
        source.replace("head ItemStack/cloneItemStack()", "after ItemStack/cloneItemStack()/itemstack", """
                ItemStack itemstack = new ItemStack(this.item, this.count, this.damage, false); // CraftBukkit
        """);
        source.insert("after ItemStack/equals(ItemStack, ItemStack)", """

            // Spigot Start
            public static boolean fastMatches(ItemStack itemstack, ItemStack itemstack1) {
                if (itemstack.isEmpty() && itemstack1.isEmpty()) {
                    return true;
                }
                if (!itemstack.isEmpty() && !itemstack1.isEmpty()) {
                    return itemstack.count == itemstack1.count && itemstack.item == itemstack1.item && itemstack.damage == itemstack1.damage;
                }
                return false;
            }
            // Spigot End
        """);
        source.insert("before ItemStack/m()", """
            public int getItemUseMaxDuration() { return m(); } // Paper - OBFHELPER
        """);
        source.insert("before ItemStack/setTag(NBTTagCompound)", """
            // Paper start - (this is just a good no conflict location)
            public org.bukkit.inventory.ItemStack asBukkitMirror() {
                return CraftItemStack.asCraftMirror(this);
            }
            public org.bukkit.inventory.ItemStack asBukkitCopy() {
                return CraftItemStack.asCraftMirror(this.cloneItemStack());
            }
            public static ItemStack fromBukkitCopy(org.bukkit.inventory.ItemStack itemstack) {
                return CraftItemStack.asNMSCopy(itemstack);
            }
            // Paper end
        """);
        source.insert("tail ItemStack/setTag(NBTTagCompound)", """
                processEnchantOrder(this.tag); // Paper
        """);
        source.insert("tail ItemStack/addEnchantment(Enchantment, int)", """
                processEnchantOrder(nbttagcompound); // Paper
        """);
        source.insert("head ItemStack/setRepairCost(int)", """
                // CraftBukkit start - remove RepairCost tag when 0 (SPIGOT-3945)
                if (i == 0) {
                    if (this.hasTag()) {
                        this.tag.remove("RepairCost");
                    }
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("tail ItemStack/a(String, AttributeModifier, EnumItemSlot)", """
            }

            @Deprecated
            public void setItem(Item item) {
                this.item = item;
                this.setData(this.getData()); // CraftBukkit - Set data again to ensure it is filtered properly
        """);
    }
}
