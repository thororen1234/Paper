package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFallingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before EntityFallingBlock/tick()/if [3/21]", "before EntityFallingBlock/tick()/call setAir", """
                        if (this.world.getType(blockposition).getBlock() == block && !CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
        """);
        source.insert("after EntityFallingBlock/tick()/call move", """

                    // Paper start - Configurable EntityFallingBlock height nerf
                    if (this.world.paperConfig.fallingBlockHeightNerf != 0 && this.locY > this.world.paperConfig.fallingBlockHeightNerf) {
                        if (this.dropItem && this.world.getGameRules().getBoolean("doEntityDrops")) {
                            this.dropItem(new ItemStack(block), 0.0F);
                        }

                        this.die();
                    }
                    // Paper end

        """);
        source.replace("before EntityFallingBlock/tick()/return [2/2]", "tail EntityFallingBlock/tick()/block [15/25]", """
                                // return; // CraftBukkit
        """);
        source.replace("EntityFallingBlock/tick()/call down", """
                                    // CraftBukkit start
                                    if (iblockdata.getMaterial().isReplaceable() && (flag1 || !BlockFalling.canFallThrough(this.world.getType(blockposition.down())))) {
                                        if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, this.block).isCancelled()) {
                                            return;
                                        }
                                        this.world.setTypeAndData(blockposition, this.block, 3);
                                        // CraftBukkit end
        """);
        source.insert("before EntityFallingBlock/c(float, float)/call d", """
                            CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/c(float, float)/call d", """
                            CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/a(NBTTagCompound)/call d", """

                // Paper start - Block FallingBlocks with Command Blocks
                // Check mappings on update - dc = "repeating_command_block" - dd = "chain_command_block"
                final Block b = this.block.getBlock();
                if (this.world.paperConfig.filterNBTFromSpawnEgg && (b == Blocks.COMMAND_BLOCK || b == Blocks.REPEATING_COMMAND_BLOCK || b == Blocks.CHAIN_COMMAND_BLOCK)) {
                    this.block = Blocks.STONE.getBlockData();
                }
                // Paper end

        """);
        source.insert("tail EntityFallingBlock/a(NBTTagCompound)", """
                // Paper start - Try and load origin location from the old NBT tags for backwards compatibility
                if (nbttagcompound.hasKey("SourceLoc_x")) {
                    int srcX = nbttagcompound.getInt("SourceLoc_x");
                    int srcY = nbttagcompound.getInt("SourceLoc_y");
                    int srcZ = nbttagcompound.getInt("SourceLoc_z");
                    origin = new org.bukkit.Location(world.getWorld(), srcX, srcY, srcZ);
                }
                // Paper end
        """);
    }
}
