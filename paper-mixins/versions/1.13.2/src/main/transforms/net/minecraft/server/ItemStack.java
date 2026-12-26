package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemStack implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Locale", """
        import java.util.Collections;
        import java.util.Comparator;
        """);
        source.insert("before ItemStack", """
        // CraftBukkit start
        import com.mojang.datafixers.Dynamic;
        import java.util.List;
        import java.util.Map;

        import org.bukkit.Location;
        import org.bukkit.TreeType;
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.block.CraftBlockState;
        import org.bukkit.craftbukkit.inventory.CraftItemStack;
        import org.bukkit.craftbukkit.util.CraftMagicNumbers;
        import org.bukkit.entity.Player;
        import org.bukkit.event.block.BlockFertilizeEvent;
        import org.bukkit.event.player.PlayerItemDamageEvent;
        import org.bukkit.event.world.StructureGrowEvent;
        // CraftBukkit end

        """);
        source.replace("after ItemStack/c", "after ItemStack/a", """
            public static final ItemStack a = new ItemStack((Item) null);public static final ItemStack NULL_ITEM = a; // Paper - OBFHELPER
        """);
        source.insert("after ItemStack/e", """
            // Paper start
            private org.bukkit.craftbukkit.inventory.CraftItemStack bukkitStack;
            public org.bukkit.inventory.ItemStack getBukkitStack() {
                if (bukkitStack == null || bukkitStack.getHandle() != this) {
                    bukkitStack = org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(this);
                }
                return bukkitStack;
            }
            // Paper end
        """);
        source.replace("after ItemStack/item", "before ItemStack/h", """
            NBTTagCompound tag; // Paper -> package private
        """);
        source.insert("after ItemStack/D()", """
            // Paper start
            private static final java.util.Comparator<? super NBTTagCompound> enchantSorter = java.util.Comparator.comparing(o -> o.getString("id"));
            private void processEnchantOrder(NBTTagCompound tag) {
                if (tag == null || !tag.hasKeyOfType("Enchantments", 9)) {
                    return;
                }
                NBTTagList list = tag.getList("Enchantments", 10);
                if (list.size() < 2) {
                    return;
                }
                try {
                    //noinspection unchecked
                    list.sort((Comparator<? super NBTBase>) enchantSorter); // Paper
                } catch (Exception ignored) {}
            }
            // Paper end
        """);
        source.insert("before ItemStack/E()", """
            // Called to run this stack through the data converter to handle older storage methods and serialized items
            public void convertStack() {
                if (false && MinecraftServer.getServer() != null) { // Skip for now, causes more issues than it solves
                    // Don't convert some things - both the old and new data values are valid
                    // Conversion would make getting then impossible
                    if (this.item == Blocks.PUMPKIN.getItem() || this.item == Blocks.GRASS.getItem() || this.item == Blocks.SNOW.getItem()) {
                        return;
                    }

                    NBTTagCompound savedStack = new NBTTagCompound();
                    this.save(savedStack);
                    savedStack = (NBTTagCompound) MinecraftServer.getServer().dataConverterManager.update(DataConverterTypes.ITEM_STACK, new Dynamic(DynamicOpsNBT.a, savedStack), -1, CraftMagicNumbers.INSTANCE.getDataVersion()).getValue();
                    this.load(savedStack);
                }
            }

        """);
        source.insert("head ItemStack/E()", """
                if (this.h && this == ItemStack.a) throw new AssertionError("TRAP"); // CraftBukkit
        """);
        source.replace("before ItemStack/<init>(NBTTagCompound)", "head ItemStack/<init>(NBTTagCompound)", """
            // CraftBukkit - break into own method
            private void load(NBTTagCompound nbttagcompound) {
        """);
        source.replace("after ItemStack/<init>(NBTTagCompound)/int_literal", "after ItemStack/<init>(NBTTagCompound)/call a", """
                    // CraftBukkit start - make defensive copy as this data may be coming from the save thread
                    this.tag = (NBTTagCompound) nbttagcompound.getCompound("tag").clone();
                    processEnchantOrder(this.tag); // Paper
                    this.getItem().a(this.tag);
                    // CraftBukkit end
        """);
        source.insert("after ItemStack/<init>(NBTTagCompound)/if [2/2]", """
            }
        """);
        source.insert("before ItemStack/<init>(NBTTagCompound)/call E", """
            private ItemStack(NBTTagCompound nbttagcompound) {
                this.load(nbttagcompound);
                // CraftBukkit end
        """);
        source.replace("head ItemStack/isEmpty()", "tail ItemStack/isEmpty()", """
                return this == ItemStack.a || this.item == null || this.item == Items.AIR || this.count <= 0; // Paper
        """);
        source.replace("before ItemStack/placeItem(ItemActionContext)", "head ItemStack/placeItem(ItemActionContext)", """
            public EnumInteractionResult placeItem(ItemActionContext itemactioncontext, EnumHand enumhand) { // CraftBukkit - add hand
        """);
        source.insert("before ItemStack/placeItem(ItemActionContext)/item", """
                    // CraftBukkit start - handle all block place event logic here
                    NBTTagCompound oldData = this.getTagClone();
                    int oldCount = this.getCount();
                    World world = itemactioncontext.getWorld();

                    if (!(this.getItem() instanceof ItemBucket)) { // if not bucket
                        world.captureBlockStates = true;
                        // special case bonemeal
                        if (this.getItem() == Items.BONE_MEAL) {
                            world.captureTreeGeneration = true;
                        }
                    }
        """);
        source.insert("after ItemStack/placeItem(ItemActionContext)/call a", """
                    NBTTagCompound newData = this.getTagClone();
                    int newCount = this.getCount();
                    this.setCount(oldCount);
                    this.setTagClone(oldData);
                    world.captureBlockStates = false;
                    if (enuminteractionresult == EnumInteractionResult.SUCCESS && world.captureTreeGeneration && world.capturedBlockStates.size() > 0) {
                        world.captureTreeGeneration = false;
                        Location location = new Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        TreeType treeType = BlockSapling.treeType;
                        BlockSapling.treeType = null;
                        List<BlockState> blocks = (List<BlockState>) world.capturedBlockStates.clone();
                        world.capturedBlockStates.clear();
                        StructureGrowEvent structureEvent = null;
                        if (treeType != null) {
                            boolean isBonemeal = getItem() == Items.BONE_MEAL;
                            structureEvent = new StructureGrowEvent(location, treeType, isBonemeal, (Player) entityhuman.getBukkitEntity(), blocks);
                            org.bukkit.Bukkit.getPluginManager().callEvent(structureEvent);
                        }

                        BlockFertilizeEvent fertilizeEvent = new BlockFertilizeEvent(CraftBlock.at(world, blockposition), (Player) entityhuman.getBukkitEntity(), blocks);
                        fertilizeEvent.setCancelled(structureEvent != null && structureEvent.isCancelled());
                        org.bukkit.Bukkit.getPluginManager().callEvent(fertilizeEvent);

                        if (!fertilizeEvent.isCancelled()) {
                            // Change the stack to its new contents if it hasn't been tampered with.
                            if (this.getCount() == oldCount && Objects.equals(this.tag, oldData)) {
                                this.setTag(newData);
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
        source.replace("after ItemStack/placeItem(ItemActionContext)/equal_to", "after ItemStack/placeItem(ItemActionContext)/expression_statement", """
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
                            world.capturedTileEntities.clear(); // Paper - clear out tile entities as chests and such will pop loot
                            // revert back all captured blocks
                            for (BlockState blockstate : blocks) {
                                blockstate.update(true, false);
                            }

                            // Brute force all possible updates
                            BlockPosition placedPos = ((CraftBlock) placeEvent.getBlock()).getPosition();
                            for (EnumDirection dir : EnumDirection.values()) {
                                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, placedPos.shift(dir)));
                            }
                        } else {
                            // Change the stack to its new contents if it hasn't been tampered with.
                            if (this.getCount() == oldCount && Objects.equals(this.tag, oldData)) {
                                this.setTag(newData);
                                this.setCount(newCount);
                            }

                            for (Map.Entry<BlockPosition, TileEntity> e : world.capturedTileEntities.entrySet()) {
                                world.setTileEntity(e.getKey(), e.getValue());
                            }

                            for (BlockState blockstate : blocks) {
                                int updateFlag = ((CraftBlockState) blockstate).getFlag();
                                IBlockData oldBlock = ((CraftBlockState) blockstate).getHandle();
                                BlockPosition newblockposition = ((CraftBlockState) blockstate).getPosition();
                                IBlockData block = world.getType(newblockposition);

                                if (!(block.getBlock() instanceof BlockTileEntity)) { // Containers get placed automatically
                                    block.getBlock().onPlace(block, world, newblockposition, oldBlock);
                                }

                                world.notifyAndUpdatePhysics(newblockposition, null, oldBlock, block, world.getType(newblockposition), updateFlag); // send null chunk as chunk.k() returns false by this point
                            }

                            // Special case juke boxes as they update their tile entity. Copied from ItemRecord.
                            // PAIL: checkme on updates.
                            if (this.item instanceof ItemRecord) {
                                ((BlockJukeBox) Blocks.JUKEBOX).a(world, blockposition, world.getType(blockposition), this);
                                world.a((EntityHuman) null, 1010, blockposition, Item.getId(this.item));
                                this.subtract(1);
                                entityhuman.a(StatisticList.PLAY_RECORD);
                            }

                            if (this.item == Items.WITHER_SKELETON_SKULL) { // Special case skulls to allow wither spawns to be cancelled
                                BlockPosition bp = blockposition;
                                if (!world.getType(blockposition).getMaterial().isReplaceable()) {
                                    if (!world.getType(blockposition).getMaterial().isBuildable()) {
                                        bp = null;
                                    } else {
                                        bp = bp.shift(itemactioncontext.getClickedFace());
                                    }
                                }
                                if (bp != null) {
                                    TileEntity te = world.getTileEntity(bp);
                                    if (te instanceof TileEntitySkull) {
                                        BlockWitherSkull.a(world, bp, (TileEntitySkull) te);
                                    }
                                }
                            }

                            // SPIGOT-4678
                            if (this.item instanceof ItemSign && ItemSign.openSign != null) {
                                try {
                                    entityhuman.openSign((TileEntitySign) world.getTileEntity(ItemSign.openSign));
                                } finally {
                                    ItemSign.openSign = null;
                                }
                            }

                            // SPIGOT-1288 - play sound stripped from ItemBlock
                            if (this.item instanceof ItemBlock) {
                                SoundEffectType soundeffecttype = ((ItemBlock) this.item).getBlock().getStepSound();
                                world.a(entityhuman, blockposition, soundeffecttype.e(), SoundCategory.BLOCKS, (soundeffecttype.a() + 1.0F) / 2.0F, soundeffecttype.b() * 0.8F);
                            }

                            entityhuman.b(StatisticList.ITEM_USED.b(item));
                        }
        """);
        source.insert("after ItemStack/placeItem(ItemActionContext)/if [2/2]", """
                    world.capturedTileEntities.clear();
                    world.capturedBlockStates.clear();
                    // CraftBukkit end
        """);
        source.replace("ItemStack/save(NBTTagCompound)/call set", """
                    nbttagcompound.set("tag", this.tag.clone()); // CraftBukkit - make defensive copy, data is going to another thread
        """);
        source.insert("head ItemStack/setDamage(int)", """
                // CraftBukkit start - remove Damage tag if 0
                if (i <= 0) {
                    this.c("Damage"); // PAIL removeTag
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("after ItemStack/isDamaged(int, Random, EntityPlayer)/minus_assignment", """
                        // CraftBukkit start
                        if (entityplayer != null) {
                            PlayerItemDamageEvent event = new PlayerItemDamageEvent(entityplayer.getBukkitEntity(), CraftItemStack.asCraftMirror(this), i);
                            event.getPlayer().getServer().getPluginManager().callEvent(event);

                            if (i != event.getDamage() || event.isCancelled()) {
                                event.getPlayer().updateInventory();
                            }
                            if (event.isCancelled()) {
                                return false;
                            }

                            i = event.getDamage();
                        }
                        // CraftBukkit end
        """);
        source.insert("after ItemStack/damage(int, EntityLiving)/item", """
                            // CraftBukkit start - Check for item breaking
                            if (this.count == 1 && entityliving instanceof EntityHuman) {
                                org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerItemBreakEvent((EntityHuman) entityliving, this);
                            }
                            // CraftBukkit end
        """);
        source.replace("before ItemStack/cloneItemStack()", "after ItemStack/cloneItemStack()/itemstack", """
            public ItemStack cloneItemStack() { return cloneItemStack(false); } // Paper
            public ItemStack cloneItemStack(boolean origItem) { // Paper
                ItemStack itemstack = new ItemStack(origItem ? this.item : this.getItem(), this.count); // Paper
        """);
        source.insert("before ItemStack/k()", """
            public int getItemUseMaxDuration() { return k(); } // Paper - OBFHELPER
        """);
        source.insert("after ItemStack/getTag()", """

            // CraftBukkit start
            @Nullable
            private NBTTagCompound getTagClone() {
                return this.tag == null ? null : this.tag.clone();
            }

            private void setTagClone(@Nullable NBTTagCompound nbtttagcompound) {
                this.setTag(nbtttagcompound == null ? null : nbtttagcompound.clone());
            }
            // CraftBukkit end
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
        source.insert("before ItemStack/a(String, NBTBase)", """
            public void getOrCreateTagAndSet(String s, NBTBase nbtbase) { a(s, nbtbase);} // Paper - OBFHELPER
        """);
        source.insert("head ItemStack/setRepairCost(int)", """
                // CraftBukkit start - remove RepairCost tag when 0 (SPIGOT-3945)
                if (i == 0) {
                    this.c("RepairCost"); // PAIL removeTag
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("after ItemStack/a(String, AttributeModifier, EnumItemSlot)", """

            // CraftBukkit start
            @Deprecated
            public void setItem(Item item) {
                this.bukkitStack = null; // Paper
                this.item = item;
            }
            // CraftBukkit end
        """);
    }
}
