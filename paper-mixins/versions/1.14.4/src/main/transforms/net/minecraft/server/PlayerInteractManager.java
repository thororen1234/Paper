package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInteractManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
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
                this.player.server.getPlayerList().sendAll(new PacketPlayOutPlayerInfo(PacketPlayOutPlayerInfo.EnumPlayerInfoAction.UPDATE_GAME_MODE, new EntityPlayer[]{this.player}), this.player); // CraftBukkit
        """);
        source.replace("head PlayerInteractManager/a()", "before PlayerInteractManager/a()/iblockdata", """
                this.currentTick = MinecraftServer.currentTick; // CraftBukkit;
        """);
        source.replace("head PlayerInteractManager/a()/block [8/8]", "tail PlayerInteractManager/a()/block [8/8]", """
                        this.a(iblockdata, this.g, this.lastDigTick); // Paper - pass lastDigTick as an argument
        """);
        source.replace("before PlayerInteractManager/a(IBlockData, BlockPosition)", "after PlayerInteractManager/a(IBlockData, BlockPosition)/i", """
            // Paper start - Add startTick parameter and use it
            private float a(IBlockData iblockdata, BlockPosition blockposition) { return this.a(iblockdata, blockposition, this.k); }
            private float a(IBlockData iblockdata, BlockPosition blockposition, int startTick) {
                int i = this.currentTick - startTick;
                // Paper end
        """);
        source.insert("head PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/block [6/19]", """
                            // CraftBukkit start - fire PlayerInteractEvent
                            CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, blockposition, enumdirection, this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
        """);
        source.insert("before PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/return [1/4]", """
                            // Update any tile entity data for this block
                            TileEntity tileentity = world.getTileEntity(blockposition);
                            if (tileentity != null) {
                                this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                            }
                            // CraftBukkit end
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/if [3/14]", """

                        // CraftBukkit start
                        PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(this.player, Action.LEFT_CLICK_BLOCK, blockposition, enumdirection, this.player.inventory.getItemInHand(), EnumHand.MAIN_HAND);
                        if (event.isCancelled()) {
                            // Let the client know the block still exists
                            // Paper start - brute force neighbor blocks for any attached blocks
                            for (EnumDirection dir : EnumDirection.values()) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition.shift(dir)));
                            }
                            // Paper end
                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            // Update any tile entity data for this block
                            TileEntity tileentity = this.world.getTileEntity(blockposition);
                            if (tileentity != null) {
                                this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                            }
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/type_cast [7/9]", """
                        // this.world.douseFire((EntityHuman) null, blockposition, enumdirection); // CraftBukkit - Moved down
        """);
        source.replace("before PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/if [8/15]", "before PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/call attack", """
                        // CraftBukkit start - Swings at air do *NOT* exist.
                        if (event.useInteractedBlock() == Event.Result.DENY) {
                            // If we denied a door from opening, we need to send a correcting update to the client, as it already opened the door.
                            IBlockData data = this.world.getType(blockposition);
                            if (data.getBlock() instanceof BlockDoor) {
                                // For some reason *BOTH* the bottom/top part have to be marked updated.
                                boolean bottom = data.get(BlockDoor.HALF) == BlockPropertyDoubleBlockHalf.LOWER;
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, bottom ? blockposition.up() : blockposition.down()));
                            } else if (data.getBlock() instanceof BlockTrapdoor) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            }
                        } else if (!iblockdata.isAir()) {
        """);
        source.insert("tail PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/block [11/19]", """
                            // Allow fire punching to be blocked
                            this.world.douseFire((EntityHuman) null, blockposition, enumdirection);
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/if [7/14]", """

                        if (event.useItemInHand() == Event.Result.DENY) {
                            // If we 'insta destroyed' then the client needs to be informed.
                            if (f > 1.0f) {
                                this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            }
                            return;
                        }
                        org.bukkit.event.block.BlockDamageEvent blockEvent = CraftEventFactory.callBlockDamageEvent(this.player, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.player.inventory.getItemInHand(), f >= 1.0f);

                        if (blockEvent.isCancelled()) {
                            // Let the client know the block still exists
                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            return;
                        }

                        if (blockEvent.getInstaBreak()) {
                            f = 2.0f;
                        }
                        // CraftBukkit end
        """);
        source.insert("after PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)/call a [5/8]", """
                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition)); // Paper - fixes MC-156852
        """);
        source.insert("tail PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType, EnumDirection, int)", """

                this.world.chunkPacketBlockController.onPlayerLeftClickBlock(this, blockposition, enumdirection); // Paper - Anti-Xray
        """);
        source.replace("head PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType)/block [3/3]", "tail PlayerInteractManager/a(BlockPosition, PacketPlayInBlockDig.EnumPlayerDigType)/block [3/3]", """
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition)); // CraftBukkit - SPIGOT-5196
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/iblockdata", """
                // CraftBukkit start - fire BlockBreakEvent
                org.bukkit.block.Block bblock = CraftBlock.at(world, blockposition);
                BlockBreakEvent event = null;
        """);
        source.replace("PlayerInteractManager/breakBlock(BlockPosition)/call getItem", """
                if (this.player instanceof EntityPlayer) {
                    // Sword + Creative mode pre-cancel
                    boolean isSwordNoBreak = !this.player.getItemInMainHand().getItem().a(iblockdata, this.world, blockposition, (EntityHuman) this.player);

                    // Tell client the block is gone immediately then process events
                    // Don't tell the client if its a creative sword break because its not broken!
                    if (world.getTileEntity(blockposition) == null && !isSwordNoBreak) {
                        PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, blockposition);
                        packet.block = Blocks.AIR.getBlockData();
                        this.player.playerConnection.sendPacket(packet);
                    }

                    event = new BlockBreakEvent(bblock, this.player.getBukkitEntity());

                    // Sword + Creative mode pre-cancel
                    event.setCancelled(isSwordNoBreak);

                    // Calculate default block experience
                    IBlockData nmsData = this.world.getType(blockposition);
                    Block nmsBlock = nmsData.getBlock();

                    ItemStack itemstack = this.player.getEquipment(EnumItemSlot.MAINHAND);

                    if (nmsBlock != null && !event.isCancelled() && !this.isCreative() && this.player.hasBlock(nmsBlock.getBlockData())) {
                        event.setExpToDrop(nmsBlock.getExpDrop(nmsData, this.world, blockposition, itemstack));
                    }

                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        if (isSwordNoBreak) {
                            return false;
                        }
                        // Let the client know the block still exists
                        this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));

                        // Brute force all possible updates
                        for (EnumDirection dir : EnumDirection.values()) {
                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition.shift(dir)));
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

                if (false && !this.player.getItemInMainHand().getItem().a(iblockdata, (World) this.world, blockposition, (EntityHuman) this.player)) { // CraftBukkit - false
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/tileentity", """
                    iblockdata = this.world.getType(blockposition); // CraftBukkit - update state from plugins
                    if (iblockdata.isAir()) return false; // CraftBukkit - A plugin set block to air without cancelling
        """);
        source.insert("head PlayerInteractManager/breakBlock(BlockPosition)/block [6/10]", """
                        // CraftBukkit start
                        org.bukkit.block.BlockState state = bblock.getState();
                        world.captureDrops = new ArrayList<>();
                        // CraftBukkit end
        """);
        source.replace("after PlayerInteractManager/breakBlock(BlockPosition)/call isCreative", "tail PlayerInteractManager/breakBlock(BlockPosition)/block [8/10]", """
                            // return true; // CraftBukkit
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/call a [5/6]", """
                            ItemStack itemstack1 = flag && flag1 && event.isDropItems() && !itemstack.isEmpty() ? itemstack.cloneItemStack() : ItemStack.a; // Paper - MC-136865 - clone before use
        """);
        source.replace("before PlayerInteractManager/breakBlock(BlockPosition)/use flag1", "after PlayerInteractManager/breakBlock(BlockPosition)/itemstack1", """
                            if (flag && flag1 && event.isDropItems()) { // CraftBukkit - Check if block should drop items
                                //ItemStack itemstack1 = itemstack.isEmpty() ? ItemStack.a : itemstack.cloneItemStack(); // Paper - MC-136865 - move up
        """);
        source.replace("before PlayerInteractManager/breakBlock(BlockPosition)/return [5/5]", "tail PlayerInteractManager/breakBlock(BlockPosition)/block [9/10]", """
                            // return true; // CraftBukkit
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/if [4/5]", """
                        // CraftBukkit start
                        if (event.isDropItems()) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockDropItemEvent(bblock, state, this.player, world.captureDrops);
                        }
                        world.captureDrops = null;

                        // Drop event experience
                        if (flag && event != null) {
                            iblockdata.getBlock().dropExperience(this.world, blockposition, event.getExpToDrop(), this.player); // Paper
                        }

                        return true;
                        // CraftBukkit end
        """);
        source.insert("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)", """
            // CraftBukkit start - whole method
            public boolean interactResult = false;
            public boolean firedInteract = false;
        """);
        source.insert("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/iblockdata", """
                EnumInteractionResult enuminteractionresult = EnumInteractionResult.PASS;
                boolean cancelledBlock = false;
        """);
        source.insert("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/call b", """
                    ITileInventory itileinventory = iblockdata.b(world, blockposition);
                    cancelledBlock = !(itileinventory instanceof ITileInventory);
                }

                if (entityhuman.getCooldownTracker().hasCooldown(itemstack.getItem())) {
                    cancelledBlock = true;
                }

                PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(entityhuman, Action.RIGHT_CLICK_BLOCK, blockposition, movingobjectpositionblock.getDirection(), itemstack, cancelledBlock, enumhand);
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
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/call interact", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/call getItem", """
                    if (!flag1) {
                        enuminteractionresult = iblockdata.interact(world, entityhuman, enumhand, movingobjectpositionblock) ? EnumInteractionResult.SUCCESS : EnumInteractionResult.FAIL;
                    }

                    if (!itemstack.isEmpty() && enuminteractionresult != EnumInteractionResult.SUCCESS && !interactResult) { // add !interactResult SPIGOT-764
        """);
        source.replace("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/i", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/enuminteractionresult", """
                            enuminteractionresult = itemstack.placeItem(itemactioncontext, enumhand);
        """);
        source.replace("head PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/block [9/10]", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/block [9/10]", """
                            return itemstack.placeItem(itemactioncontext, enumhand);
        """);
        source.replace("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/if [4/4]", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)/block [10/10]", "");
        source.insert("tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, MovingObjectPositionBlock)", """
                return enuminteractionresult;
                // CraftBukkit end
        """);
    }
}
