package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInteractManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.ArrayList;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.block.BlockBreakEvent;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.Event;
        import org.bukkit.event.block.Action;
        import org.bukkit.event.player.PlayerInteractEvent;
        // CraftBukkit end
        """);
        source.replace("PlayerInteractManager/setGameMode(EnumGamemode)/new_array", """
                this.player.server.getPlayerList().sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_GAME_MODE, new EntityPlayer[] { this.player}), this.player); // CraftBukkit
        """);
        source.replace("head PlayerInteractManager/a()", "before PlayerInteractManager/a()/f", """
                this.currentTick = MinecraftServer.currentTick; // CraftBukkit;
        """);
        source.insert("head PlayerInteractManager/a(BlockPosition, EnumDirection)", """
                // CraftBukkit start
                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, blockposition, enumdirection, this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
                if (event.isCancelled()) {
                    // Let the client know the block still exists
                    ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                    // Paper start - brute force neighbor blocks for any attached blocks
                    for (EnumDirection dir : EnumDirection.values()) {
                        ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition.shift(dir)));
                    }
                    // Paper end
                    // Update any tile entity data for this block
                    TileEntity tileentity = this.world.getTileEntity(blockposition);
                    if (tileentity != null) {
                        this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                    }
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerInteractManager/a(BlockPosition, EnumDirection)/type_cast [2/3]", "before PlayerInteractManager/a(BlockPosition, EnumDirection)/access lastDigTick", """
                    // this.world.douseFire((EntityHuman) null, blockposition, enumdirection); // CraftBukkit - Moved down
        """);
        source.replace("before PlayerInteractManager/a(BlockPosition, EnumDirection)/if [8/9]", "before PlayerInteractManager/a(BlockPosition, EnumDirection)/call attack", """
                    // CraftBukkit start - Swings at air do *NOT* exist.
                    if (event.useInteractedBlock() == Event.Result.DENY) {
                        // If we denied a door from opening, we need to send a correcting update to the client, as it already opened the door.
                        IBlockData data = this.world.getType(blockposition);
                        if (data.getBlock() instanceof BlockDoor) {
                            // For some reason *BOTH* the bottom/top part have to be marked updated.
                            boolean bottom = data.get(BlockDoor.HALF) == BlockPropertyDoubleBlockHalf.LOWER;
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, bottom ? blockposition.up() : blockposition.down()));
                        } else if (data.getBlock() instanceof BlockTrapdoor) {
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                        }
                    } else if (!iblockdata.isAir()) {
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition, EnumDirection)/call getDamage", """
                        // Allow fire punching to be blocked
                        this.world.douseFire((EntityHuman) null, blockposition, enumdirection);
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition, EnumDirection)/if [8/9]", """

                    if (event.useItemInHand() == Event.Result.DENY) {
                        // If we 'insta destroyed' then the client needs to be informed.
                        if (f > 1.0f) {
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                        }
                        return;
                    }
                    org.bukkit.event.block.BlockDamageEvent blockEvent = CraftEventFactory.callBlockDamageEvent(this.player, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.player.inventory.getItemInHand(), f >= 1.0f);

                    if (blockEvent.isCancelled()) {
                        // Let the client know the block still exists
                        ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                        return;
                    }

                    if (blockEvent.getInstaBreak()) {
                        f = 2.0f;
                    }
                    // CraftBukkit end
        """);
        source.insert("tail PlayerInteractManager/a(BlockPosition, EnumDirection)", """

                this.world.chunkPacketBlockController.onPlayerLeftClickBlock(this, blockposition, enumdirection); // Paper - Anti-Xray
        """);
        source.insert("before PlayerInteractManager/a(BlockPosition)/i", """
                    this.currentTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition)/if [2/3]", """
                // CraftBukkit start - Force block reset to client
                } else {
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                    // CraftBukkit end
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/iblockdata", """
                // CraftBukkit start - fire BlockBreakEvent
                org.bukkit.block.Block bblock = CraftBlock.at(world, blockposition);
                BlockBreakEvent event = null;
        """);
        source.replace("PlayerInteractManager/breakBlock(BlockPosition)/type_cast", """
                if (this.player instanceof EntityPlayer) {
                    // Sword + Creative mode pre-cancel
                    boolean isSwordNoBreak = !this.player.getItemInMainHand().getItem().a(iblockdata, this.world, blockposition, (EntityHuman) this.player);

                    // Tell client the block is gone immediately then process events
                    // Don't tell the client if its a creative sword break because its not broken!
                    if (world.getTileEntity(blockposition) == null && !isSwordNoBreak) {
                        PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, blockposition);
                        packet.block = Blocks.AIR.getBlockData();
                        ((EntityPlayer) this.player).playerConnection.sendPacket(packet);
                    }

                    event = new BlockBreakEvent(bblock, this.player.getBukkitEntity());

                    // Sword + Creative mode pre-cancel
                    event.setCancelled(isSwordNoBreak);

                    // Calculate default block experience
                    IBlockData nmsData = this.world.getType(blockposition);
                    Block nmsBlock = nmsData.getBlock();

                    ItemStack itemstack = this.player.getEquipment(EnumItemSlot.MAINHAND);

                    if (nmsBlock != null && !event.isCancelled() && !this.isCreative() && this.player.hasBlock(nmsBlock.getBlockData())) {
                        // Copied from block.a(World world, EntityHuman entityhuman, BlockPosition blockposition, IBlockData iblockdata, @Nullable TileEntity tileentity, ItemStack itemstack)
                        // PAIL: checkme each update
                        if (!(nmsBlock.X_() && EnchantmentManager.getEnchantmentLevel(Enchantments.SILK_TOUCH, itemstack) > 0)) {
                            int bonusLevel = EnchantmentManager.getEnchantmentLevel(Enchantments.LOOT_BONUS_BLOCKS, itemstack);

                            event.setExpToDrop(nmsBlock.getExpDrop(nmsData, this.world, blockposition, bonusLevel));
                        }
                    }

                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        if (isSwordNoBreak) {
                            return false;
                        }
                        // Let the client know the block still exists
                        ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));

                        // Brute force all possible updates
                        for (EnumDirection dir : EnumDirection.values()) {
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition.shift(dir)));
                        }

                        // Update any tile entity data for this block
                        TileEntity tileentity = this.world.getTileEntity(blockposition);
                        if (tileentity != null) {
                            this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                        }
                        return false;
                    }
                }
                // CraftBukkit end

                if (false && !this.player.getItemInMainHand().getItem().a(iblockdata, this.world, blockposition, (EntityHuman) this.player)) { // CraftBukkit - false
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/tileentity", """
                    iblockdata = this.world.getType(blockposition); // CraftBukkit - update state from plugins
                    if (iblockdata.isAir()) return false; // CraftBukkit - A plugin set block to air without cancelling
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/use Block", """

                    // CraftBukkit start - Special case skulls, their item data comes from a tile entity (Also check if block should drop items)
                    // And shulker boxes too for duplication on BlockPlaceEvent cancel reasons (Also check if block should drop items)
                    if (((iblockdata.getBlock() instanceof BlockSkullAbstract && !this.isCreative()) || iblockdata.getBlock() instanceof BlockShulkerBox) && event.isDropItems()) {
                        org.bukkit.block.BlockState state = bblock.getState();
                        world.captureDrops = new ArrayList<>();

                        iblockdata.getBlock().dropNaturally(iblockdata, world, blockposition, 1.0F, 0);
                        boolean flag = this.c(blockposition);

                        if (event.isDropItems()) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, world.captureDrops);
                        }

                        world.captureDrops = null;
                        return flag;
                    }
                    // CraftBukkit end
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/flag", """
                        // CraftBukkit start
                        org.bukkit.block.BlockState state = bblock.getState();
                        world.captureDrops = new ArrayList<>();
                        // CraftBukkit end
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/call a [3/4]", """
                            ItemStack itemstack2 = flag && flag1 && event.isDropItems() && !itemstack1.isEmpty() ? itemstack1.cloneItemStack() : ItemStack.a; // Paper - MC-136865 - clone before use
        """);
        source.replace("before PlayerInteractManager/breakBlock(BlockPosition)/use flag1", "after PlayerInteractManager/breakBlock(BlockPosition)/itemstack2", """
                            // CraftBukkit start - Check if block should drop items
                            if (flag && flag1 && event.isDropItems()) {
                                //ItemStack itemstack2 = itemstack1.isEmpty() ? ItemStack.a : itemstack1.cloneItemStack(); // Paper - MC-136865 - move up
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/if [9/9]", """
                            // CraftBukkit end
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/if [8/9]", """

                        if (event.isDropItems()) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, world.captureDrops);
                        }
                        world.captureDrops = null;
                        // CraftBukkit end

                        // CraftBukkit start - Drop event experience
                        if (flag && event != null) {
                            iblockdata.getBlock().dropExperience(this.world, blockposition, event.getExpToDrop(), this.player); // Paper
                        }
                        // CraftBukkit end
        """);
        source.insert("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)", """
            // CraftBukkit start - whole method
            public boolean interactResult = false;
            public boolean firedInteract = false;
        """);
        source.insert("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/iblockdata", """
                EnumInteractionResult enuminteractionresult = EnumInteractionResult.PASS;
                if (iblockdata.isAir()) return enuminteractionresult;
                boolean cancelledBlock = false;
        """);
        source.insert("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/equal_to", """
                    TileEntity tileentity = world.getTileEntity(blockposition);
                    cancelledBlock = !(tileentity instanceof ITileInventory || tileentity instanceof IInventory);
                }

                if (entityhuman.getCooldownTracker().a(itemstack.getItem())) {
                    cancelledBlock = true;
                }

                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(entityhuman, Action.RIGHT_CLICK_BLOCK, blockposition, enumdirection, itemstack, cancelledBlock, enumhand);
                firedInteract = true;
                interactResult = event.useItemInHand() == Event.Result.DENY;

                if (event.useInteractedBlock() == Event.Result.DENY) {
                    // If we denied a door from opening, we need to send a correcting update to the client, as it already opened the door.
                    if (iblockdata.getBlock() instanceof BlockDoor) {
                        boolean bottom = iblockdata.get(BlockDoor.HALF) == BlockPropertyDoubleBlockHalf.LOWER;
                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bottom ? blockposition.up() : blockposition.down()));
                    } else if (iblockdata.getBlock() instanceof BlockCake) {
                        ((EntityPlayer) entityhuman).getBukkitEntity().sendHealthUpdate(); // SPIGOT-1341 - reset health for cake
                    // Paper start  - extend Player Interact cancellation // TODO: consider merging this into the extracted method
                    } else if (iblockdata.getBlock() instanceof BlockStructure) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutCloseWindow());
                    } else if (iblockdata.getBlock() instanceof BlockCommand) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutCloseWindow());
                    } else if (iblockdata.getBlock() instanceof BlockFlowerPot) {
                        // Send a block change to air and then send back the correct block, just to make the client happy
                        PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, blockposition);
                        packet.block = Blocks.AIR.getBlockData();
                        this.player.playerConnection.sendPacket(packet);

                        this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));

                        TileEntity tileentity = this.world.getTileEntity(blockposition);
                        if (tileentity != null) {
                            player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                        }
                    }
                    // Paper end - extend Player Interact cancellation
                    ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-2867
                    enuminteractionresult = (event.useItemInHand() != Event.Result.ALLOW) ? EnumInteractionResult.SUCCESS : EnumInteractionResult.PASS;
                } else if (this.gamemode == EnumGamemode.SPECTATOR) {
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call interact", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call a", """
                    if (!flag1) {
                        enuminteractionresult = iblockdata.interact(world, blockposition, entityhuman, enumhand, enumdirection, f, f1, f2) ? EnumInteractionResult.SUCCESS : EnumInteractionResult.FAIL;
                    }

                    if (!itemstack.isEmpty() && enuminteractionresult != EnumInteractionResult.SUCCESS && !interactResult) { // add !interactResult SPIGOT-764
        """);
        source.replace("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/i", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/enuminteractionresult", """
                            enuminteractionresult = itemstack.placeItem(itemactioncontext, enumhand);
        """);
        source.replace("head PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [11/12]", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [11/12]", """
                            return itemstack.placeItem(itemactioncontext, enumhand);
        """);
        source.replace("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/if [7/7]", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [12/12]", "");
        source.insert("tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)", """
                return enuminteractionresult;
                // CraftBukkit end
        """);
    }
}
