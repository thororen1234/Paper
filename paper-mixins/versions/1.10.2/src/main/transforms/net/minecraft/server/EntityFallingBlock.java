package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFallingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access ArrayList", """
        import java.util.Arrays;
        """);
        source.insert("before use javax", """
        import java.util.List;
        """);
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("before EntityFallingBlock/m()/if [3/18]", "before EntityFallingBlock/m()/call setAir", """
                        if (this.world.getType(blockposition).getBlock() == block && !CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, Blocks.AIR, 0).isCancelled()) {
        """);
        source.insert("after EntityFallingBlock/m()/call move", """

                    // Paper start - Configurable EntityFallingBlock height nerf
                    if (this.world.paperConfig.fallingBlockHeightNerf != 0 && this.locY > this.world.paperConfig.fallingBlockHeightNerf) {
                        if (this.dropItem && this.world.getGameRules().getBoolean("doEntityDrops")) {
                            this.a(new ItemStack(block, 1, block.getDropData(this.block)), 0.0F);
                        }

                        this.die();
                    }
                    // Paper end

        """);
        source.replace("after EntityFallingBlock/m()/iblockdata", "after EntityFallingBlock/m()/minus", """
                            if (!isOnGround()) {
        """);
        source.replace("before EntityFallingBlock/m()/return [2/2]", "tail EntityFallingBlock/m()/block [10/21]", """
                                if (this.world.paperConfig.altFallingBlockOnGround) return; // Paper
        """);
        source.replace("EntityFallingBlock/m()/call down", """
                                    // CraftBukkit start
                                    if (this.world.a(block, blockposition, true, EnumDirection.UP, (Entity) null, (ItemStack) null) && !BlockFalling.i(this.world.getType(blockposition.down()))) {
                                        if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, this.block.getBlock(), this.block.getBlock().toLegacyData(this.block)).isCancelled()) {
                                            return;
                                        }
                                        this.world.setTypeAndData(blockposition, this.block, 3);
                                        // CraftBukkit end
        """);
        source.insert("before EntityFallingBlock/e(float, float)", """
            // Paper start
            private boolean isOnGround() {
                BlockPosition where = new BlockPosition(this.locX, this.locY - 0.009999999776482582D, this.locZ);
                boolean cannotMoveThrough = !BlockFalling.canMoveThrough(this.world.getType(where));
                if (!this.world.paperConfig.altFallingBlockOnGround) return cannotMoveThrough;

                if (cannotMoveThrough) {
                    return true;
                }

                IBlockData blockData = this.world.getType(where.down());
                if (BlockFalling.canMoveThrough(blockData)) {
                    return false;
                }

                List<AxisAlignedBB> list = new ArrayList<>();
                addCollisions(blockData, getWorld(), where, this.getBoundingBox(), list, this);
                return list.size() > 0;
            }

            // OBFHELPER
            private void addCollisions(IBlockData blockData, World world, BlockPosition where, AxisAlignedBB collider, List<AxisAlignedBB> list, Entity entity) {
                blockData.a(world, where, collider, list, entity);
            }
            // Paper end

        """);
        source.insert("before EntityFallingBlock/e(float, float)/call d", """
                            CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/e(float, float)/call d", """
                            CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.insert("before EntityFallingBlock/a(NBTTagCompound)/access ticksLived", """
                // Paper start - Block FallingBlocks with Command Blocks
                // Check mappings on update - dc = "repeating_command_block" - dd = "chain_command_block"
                final Block b = this.block.getBlock();
                if (this.world.paperConfig.filterNBTFromSpawnEgg && (b == Blocks.COMMAND_BLOCK || b == Blocks.dc || b == Blocks.dd)) {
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
        source.insert("tail EntityFallingBlock", """

            // Paper start - Old TNT cannon behaviors
            @Override
            public double getDistance(double d0, double d1, double d2) {
                if (!world.paperConfig.oldCannonBehaviors) return super.getDistance(d0, d1, d2);

                double newX = this.locX - d0;
                double newY = this.locY + this.getHeadHeight() - d1;
                double newZ = this.locZ - d2;

                return (double) MathHelper.sqrt(newX * newX + newY * newY + newZ * newZ);
            }


            // Paper end
        """);
    }
}
