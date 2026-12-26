package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class PlayerInteractManagerEdits {

    private PlayerInteractManagerEdits() {
    }

    public static void fireBlockDamageEvent(final Source source) {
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
    }

    public static void fireBreakEvent(final Source source) {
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
    }
}
