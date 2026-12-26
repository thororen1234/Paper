package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PlayerInteractManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import java.util.ArrayList;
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
                    cancelBreakBlock(blockposition, this.world.getType(blockposition)); // Paper - Avoid visual issues on the client
                    // Update any tile entity data for this block
                    TileEntity tileentity = this.world.getTileEntity(blockposition);
                    if (tileentity != null) {
                        this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                    }
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("before PlayerInteractManager/a(BlockPosition, EnumDirection)/type_cast [2/4]", "before PlayerInteractManager/a(BlockPosition, EnumDirection)/access lastDigTick", """
                    // this.world.douseFire((EntityHuman) null, blockposition, enumdirection); // CraftBukkit - Moved down
        """);
        source.replace("before PlayerInteractManager/a(BlockPosition, EnumDirection)/if [8/9]", "before PlayerInteractManager/a(BlockPosition, EnumDirection)/call attack", """
                    // CraftBukkit start - Swings at air do *NOT* exist.
                    if (event.useInteractedBlock() == Event.Result.DENY) {
                        // If we denied a door from opening, we need to send a correcting update to the client, as it already opened the door.
                        IBlockData data = this.world.getType(blockposition);
                        if (block == Blocks.WOODEN_DOOR) {
                            // For some reason *BOTH* the bottom/top part have to be marked updated.
                            boolean bottom = data.get(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, bottom ? blockposition.up() : blockposition.down()));
                        } else if (block == Blocks.TRAPDOOR) {
                            ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                        }
                    } else if (iblockdata.getMaterial() != Material.AIR) {
        """);
        source.insert("tail PlayerInteractManager/a(BlockPosition, EnumDirection)/block [10/12]", """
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
        source.insert("after PlayerInteractManager/a(BlockPosition, EnumDirection)/call getId", """
                        this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, blockposition)); // Paper - MC-54026 - backport from 1.13
        """);
        source.insert("tail PlayerInteractManager/a(BlockPosition, EnumDirection)", """

                this.world.chunkPacketBlockController.updateNearbyBlocks(this.world, blockposition); // Paper - Anti-Xray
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
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)", """
            // Paper start - Extra method to avoid visual issues on the client when cancelling block breaks
            private void cancelBreakBlock(BlockPosition position, IBlockData data) {
                Block block = data.getBlock();
                // Send other half of the door
                if (block instanceof BlockDoor) {
                    boolean bottom = data.get(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bottom ? position.up() : position.down()));
                } else if (block instanceof BlockTallPlant) {
                    boolean bottom = data.get(BlockTallPlant.HALF) == BlockTallPlant.EnumTallPlantHalf.LOWER;
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bottom ? position.up() : position.down()));
                } else if (block instanceof BlockPistonExtension) {
                    BlockPosition piston = position.shift(data.get(BlockPistonExtension.FACING).opposite());
                    this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, piston));
                } else if (block instanceof BlockBed) {
                    if (data.get(BlockBed.PART) == BlockBed.EnumBedPart.FOOT) {
                        // Restore head of bed
                        BlockPosition head = position.shift(data.get(BlockBed.FACING));
                        this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(world, head));

                        TileEntity tileentity = this.world.getTileEntity(head);
                        if (tileentity != null) {
                            this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                        }
                    }
                }
            }
            // Paper end

        """);
        source.replace("head PlayerInteractManager/breakBlock(BlockPosition)", "after PlayerInteractManager/breakBlock(BlockPosition)/call getItem", """
                // CraftBukkit start - fire BlockBreakEvent
                BlockBreakEvent event = null;

                if (this.player instanceof EntityPlayer) {
                    org.bukkit.block.Block block = this.world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());

                    // Sword + Creative mode pre-cancel
                    boolean isSwordNoBreak = this.gamemode.isCreative() && !this.player.getItemInMainHand().isEmpty() && this.player.getItemInMainHand().getItem() instanceof ItemSword;

                    // Tell client the block is gone immediately then process events
                    // Don't tell the client if its a creative sword break because its not broken!
                    if (world.getTileEntity(blockposition) == null && !isSwordNoBreak) {
                        PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, blockposition);
                        packet.block = Blocks.AIR.getBlockData();
                        ((EntityPlayer) this.player).playerConnection.sendPacket(packet);
                    }

                    event = new BlockBreakEvent(block, this.player.getBukkitEntity());

                    // Sword + Creative mode pre-cancel
                    event.setCancelled(isSwordNoBreak);

                    // Calculate default block experience
                    IBlockData nmsData = this.world.getType(blockposition);
                    Block nmsBlock = nmsData.getBlock();

                    ItemStack itemstack = this.player.getEquipment(EnumItemSlot.MAINHAND);

                    if (nmsBlock != null && !event.isCancelled() && !this.isCreative() && this.player.hasBlock(nmsBlock.getBlockData())) {
                        // Copied from block.a(World world, EntityHuman entityhuman, BlockPosition blockposition, IBlockData iblockdata, @Nullable TileEntity tileentity, ItemStack itemstack)
                        // PAIL: checkme each update
                        if (!(nmsBlock.o() && EnchantmentManager.getEnchantmentLevel(Enchantments.SILK_TOUCH, itemstack) > 0)) {
                            int bonusLevel = EnchantmentManager.getEnchantmentLevel(Enchantments.LOOT_BONUS_BLOCKS, itemstack);

                            event.setExpToDrop(nmsBlock.getExpDrop(this.world, nmsData, bonusLevel));
                        }
                    }

                    this.world.getServer().getPluginManager().callEvent(event);

                    if (event.isCancelled()) {
                        if (isSwordNoBreak) {
                            return false;
                        }
                        // Let the client know the block still exists
                        ((EntityPlayer) this.player).playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));
                        cancelBreakBlock(blockposition, nmsData); // Paper - Move cancellation code to extra "cancelBreakBlock" method
                        // Update any tile entity data for this block
                        TileEntity tileentity = this.world.getTileEntity(blockposition);
                        if (tileentity != null) {
                            this.player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                        }
                        return false;
                    }
                }
                if (false && this.gamemode.isCreative() && !this.player.getItemInMainHand().isEmpty() && this.player.getItemInMainHand().getItem() instanceof ItemSword) { // CraftBukkit - false
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/iblockdata", """
                    if (iblockdata.getBlock() == Blocks.AIR) return false; // CraftBukkit - A plugin set block to air without cancelling
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/block [4/15]", """

                    // CraftBukkit start - Special case skulls, their item data comes from a tile entity (Also check if block should drop items)
                    if (iblockdata.getBlock() == Blocks.SKULL && !this.isCreative() && event.isDropItems()) {
                        iblockdata.getBlock().dropNaturally(world, blockposition, iblockdata, 1.0F, 0);
                        return this.c(blockposition);
                    }

                    // And shulker boxes too for duplication on cancel reasons (Also check if block should drop items)
                    if (iblockdata.getBlock() instanceof BlockShulkerBox && event.isDropItems()) {
                        iblockdata.getBlock().dropNaturally(world, blockposition, iblockdata, 1.0F, 0);
                        return this.c(blockposition);
                    }
                    // CraftBukkit end
        """);
        source.insert("before PlayerInteractManager/breakBlock(BlockPosition)/flag", """
                        // CraftBukkit start
                        world.captureDrops = new ArrayList<>();
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/flag", """
                        if (event.isDropItems()) {
                            for (EntityItem item : world.captureDrops) {
                                world.addEntity(item);
                            }
                        }
                        world.captureDrops = null;
                        // CraftBukkit end
        """);
        source.replace("PlayerInteractManager/breakBlock(BlockPosition)/use flag1", """
                            // CraftBukkit start - Check if block should drop items
                            if (flag && flag1 && event.isDropItems()) {
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/if [10/10]", """
                            // CraftBukkit end
        """);
        source.insert("after PlayerInteractManager/breakBlock(BlockPosition)/if [8/10]", """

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
        source.replace("head PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/tileentity", """
                IBlockData blockdata = world.getType(blockposition);
                EnumInteractionResult enuminteractionresult = EnumInteractionResult.FAIL;
                if (blockdata.getBlock() != Blocks.AIR) {
                    boolean cancelledBlock = false;
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/if [2/12]", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [6/16]", """
                    if (this.gamemode == EnumGamemode.SPECTATOR) {
                        TileEntity tileentity = world.getTileEntity(blockposition);
                        cancelledBlock = !(tileentity instanceof ITileInventory || tileentity instanceof IInventory);
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/return [3/9]", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/iblockdata", """
                    if (entityhuman.getCooldownTracker().a(itemstack.getItem())) {
                        cancelledBlock = true;
                    }
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call interact", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [9/16]", """
                    if (itemstack.getItem() instanceof ItemBlock && !entityhuman.isCreativeAndOp()) {
                        Block block1 = ((ItemBlock) itemstack.getItem()).getBlock();

                        if (block1 instanceof BlockCommand || block1 instanceof BlockStructure) {
                            cancelledBlock = true;
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/if [8/12]", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call a", """
                    PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(entityhuman, Action.RIGHT_CLICK_BLOCK, blockposition, enumdirection, itemstack, cancelledBlock, enumhand);
                    firedInteract = true;
                    interactResult = event.useItemInHand() == Event.Result.DENY;

                    if (event.useInteractedBlock() == Event.Result.DENY) {
                        // If we denied a door from opening, we need to send a correcting update to the client, as it already opened the door.
                        if (blockdata.getBlock() instanceof BlockDoor) {
                            boolean bottom = blockdata.get(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.LOWER;
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutBlockChange(world, bottom ? blockposition.up() : blockposition.down()));
                        } else if (blockdata.getBlock() instanceof BlockCake) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().sendHealthUpdate(); // SPIGOT-1341 - reset health for cake
                        // Paper start - extend Player Interact cancellation
                        } else if (blockdata.getBlock() instanceof BlockStructure) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutCloseWindow());
                        } else if (blockdata.getBlock() instanceof BlockCommand) {
                            ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutCloseWindow());
                        } else if (blockdata.getBlock() instanceof BlockFlowerPot) {
                            // Send a block change to air and then send back the correct block, just to make the client happy
                            PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, blockposition);
                            packet.block = Blocks.AIR.getBlockData();
                            this.player.playerConnection.sendPacket(packet);

                            this.player.playerConnection.sendPacket(new PacketPlayOutBlockChange(this.world, blockposition));

                            TileEntity tileentity = this.world.getTileEntity(blockposition);
                            if (tileentity != null) {
                                player.playerConnection.sendPacket(tileentity.getUpdatePacket());
                            }
                        // Paper end - extend Player Interact cancellation
                        }
                        ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // SPIGOT-2867
                        enuminteractionresult = (event.useItemInHand() != Event.Result.ALLOW) ? EnumInteractionResult.SUCCESS : EnumInteractionResult.PASS;
                    } else if (this.gamemode == EnumGamemode.SPECTATOR) {
                        TileEntity tileentity = world.getTileEntity(blockposition);

                        if (tileentity instanceof ITileInventory) {
                            Block block = world.getType(blockposition).getBlock();
                            ITileInventory itileinventory = (ITileInventory) tileentity;

                            if (itileinventory instanceof TileEntityChest && block instanceof BlockChest) {
                                itileinventory = ((BlockChest) block).getInventory(world, blockposition);
                            }

                            if (itileinventory != null) {
                                entityhuman.openContainer(itileinventory);
                                return EnumInteractionResult.SUCCESS;
                            }
                        } else if (tileentity instanceof IInventory) {
                            entityhuman.openContainer((IInventory) tileentity);
                            return EnumInteractionResult.SUCCESS;
                        }

        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call isCreativeAndOp", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block1", """
                        if (!entityhuman.isSneaking() || entityhuman.getItemInMainHand().isEmpty() && entityhuman.getItemInOffHand().isEmpty()) {
                            IBlockData iblockdata = world.getType(blockposition);
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/use block1", "after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/if [10/11]", """
                            enuminteractionresult = iblockdata.getBlock().interact(world, blockposition, iblockdata, entityhuman, enumhand, enumdirection, f, f1, f2) ? EnumInteractionResult.SUCCESS : EnumInteractionResult.PASS;
        """);
        source.insert("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/if [9/11]", """
                    }
        """);
        source.insert("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call isCreative", """
                    if (!itemstack.isEmpty() && enuminteractionresult != EnumInteractionResult.SUCCESS && !interactResult) { // add !interactResult SPIGOT-764
                        int i = itemstack.getData();
                        int j = itemstack.getCount();

                        enuminteractionresult = itemstack.placeItem(entityhuman, world, blockposition, enumhand, enumdirection, f, f1, f2);

                        // The item count should not decrement in Creative mode.
        """);
        source.replace("before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/i", "before PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call setData", "");
        source.replace("after PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/call setCount", "tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)/block [16/16]", "");
        source.insert("tail PlayerInteractManager/a(EntityHuman, World, ItemStack, EnumHand, BlockPosition, EnumDirection, float, float, float)", """
                return enuminteractionresult;
                // CraftBukkit end
        """);
    }
}
