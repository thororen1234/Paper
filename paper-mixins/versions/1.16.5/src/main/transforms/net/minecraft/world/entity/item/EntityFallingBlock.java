package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFallingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Tag", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.insert("after access Vec3D", """

        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/tick()/modifiers", """
                // Paper start - fix sand duping
                if (this.dead) {
                    return;
                }
                // Paper end - fix sand duping
        """);
        source.replace("before EntityFallingBlock/tick()/if [3/23]", "before EntityFallingBlock/tick()/if [4/23]", """
                        // Paper start - fix cancelling block falling causing client desync
                        if (this.world.getType(blockposition).isSameInstance(block)) {
                            if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                                if (this.world.getType(blockposition).isSameInstance(block)) { //if listener didn't update the block
                                    ((WorldServer) world).getChunkProvider().flagDirty(blockposition);
                                }
                                this.die();
                                return;
                            } else {
                                this.world.setAir(blockposition, false);
                            }
                            // Paper end - fix cancelling block falling causing client desync
        """);
        source.insert("after EntityFallingBlock/tick()/call move", """

                    // Paper start - fix sand duping
                    if (this.dead) {
                        return;
                    }
                    // Paper end - fix sand duping

                    // Paper start - Configurable EntityFallingBlock height nerf
                    if (this.world.paperConfig.fallingBlockHeightNerf != 0 && this.locY() > this.world.paperConfig.fallingBlockHeightNerf) {
                        if (this.dropItem && this.world.getGameRules().getBoolean(GameRules.DO_ENTITY_DROPS)) {
                            this.a(block);
                        }

                        this.die();
                        return;
                    }
                    // Paper end
        """);
        source.insert("before EntityFallingBlock/tick()/call setTypeAndData", """
                                        // CraftBukkit start
                                        if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, this.block).isCancelled()) {
                                            return;
                                        }
                                        // CraftBukkit end
        """);
        source.insert("before EntityFallingBlock/b(float, float)/call d", """
                            CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/b(float, float)/call d", """
                            CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/loadData(NBTTagCompound)/call c", """
                // Paper start - Block FallingBlocks with Command Blocks
                // Check mappings on update - dc = "repeating_command_block" - dd = "chain_command_block"
                final Block b = this.block.getBlock();
                if (this.world.paperConfig.filterNBTFromSpawnEgg && (b == Blocks.COMMAND_BLOCK || b == Blocks.REPEATING_COMMAND_BLOCK || b == Blocks.CHAIN_COMMAND_BLOCK)) {
                    this.block = Blocks.STONE.getBlockData();
                }
                // Paper end
        """);
        source.insert("tail EntityFallingBlock/loadData(NBTTagCompound)", """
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
