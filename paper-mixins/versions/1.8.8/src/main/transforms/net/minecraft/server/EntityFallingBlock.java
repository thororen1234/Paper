package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityFallingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Iterator", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.replace("after EntityFallingBlock/e", "after EntityFallingBlock/hurtEntities", """
            public boolean hurtEntities; // PAIL: private -> public
        """);
        source.insert("after EntityFallingBlock/tileEntityData", """
            public org.bukkit.Location sourceLoc; // PaperSpigot
        """);
        source.insert("before EntityFallingBlock/<init>(World)", """
            // PaperSpigot start - Add FallingBlock source location API
        """);
        source.insert("head EntityFallingBlock/<init>(World)", """
                this(null, world);
            }

            public EntityFallingBlock(org.bukkit.Location loc, World world) {
        """);
        source.insert("tail EntityFallingBlock/<init>(World)", """
                sourceLoc = loc;
                this.loadChunks = world.paperSpigotConfig.loadUnloadedFallingBlocks; // PaperSpigot
        """);
        source.insert("head EntityFallingBlock/<init>(World, double, double, double, IBlockData)", """
                this(null, world, d0, d1, d2, iblockdata);
            }

            public EntityFallingBlock(org.bukkit.Location loc, World world, double d0, double d1, double d2, IBlockData iblockdata) {
        """);
        source.insert("after EntityFallingBlock/<init>(World, double, double, double, IBlockData)/call super", """
                sourceLoc = loc;
            // PaperSpigot end
        """);
        source.insert("tail EntityFallingBlock/<init>(World, double, double, double, IBlockData)", """
                this.loadChunks = world.paperSpigotConfig.loadUnloadedFallingBlocks; // PaperSpigot
        """);
        source.replace("before EntityFallingBlock/t_()/if [3/16]", "before EntityFallingBlock/t_()/call setAir", """
                        if (this.world.getType(blockposition).getBlock() == block && !CraftEventFactory.callEntityChangeBlockEvent(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.AIR, 0).isCancelled()) {
        """);
        source.insert("after EntityFallingBlock/t_()/call setAir", """
                            world.spigotConfig.antiXrayInstance.updateNearbyBlocks(world, blockposition); // Spigot
        """);
        source.insert("after EntityFallingBlock/t_()/call move", """

                    // PaperSpigot start - Remove entities in unloaded chunks
                    if (this.inUnloadedChunk && world.paperSpigotConfig.removeUnloadedFallingBlocks) {
                        this.die();
                    }
                    // PaperSpigot end

                    // PaperSpigot start - Drop falling blocks above the specified height
                    if (this.world.paperSpigotConfig.fallingBlockHeightNerf != 0 && this.locY > this.world.paperSpigotConfig.fallingBlockHeightNerf) {
                        if (this.dropItem) {
                            this.a(new ItemStack(block, 1, block.getDropData(this.block)), 0.0F);
                        }

                        this.die();
                    }
                    // PaperSpigot end

        """);
        source.replace("EntityFallingBlock/t_()/call down", """
                                    if (this.world.a(block, blockposition, true, EnumDirection.UP, (Entity) null, (ItemStack) null) && !BlockFalling.canFall(this.world, blockposition.down()) /* mimic the false conditions of setTypeIdAndData */ && blockposition.getX() >= -30000000 && blockposition.getZ() >= -30000000 && blockposition.getX() < 30000000 && blockposition.getZ() < 30000000 && blockposition.getY() >= 0 && blockposition.getY() < 256 && this.world.getType(blockposition) != this.block) {
                                        if (CraftEventFactory.callEntityChangeBlockEvent(this, blockposition.getX(), blockposition.getY(), blockposition.getZ(), this.block.getBlock(), this.block.getBlock().toLegacyData(this.block)).isCancelled()) {
                                            return;
                                        }
                                        this.world.setTypeAndData(blockposition, this.block, 3);
                                        world.spigotConfig.antiXrayInstance.updateNearbyBlocks(world, blockposition); // Spigot
                                        // CraftBukkit end
        """);
        source.insert("before EntityFallingBlock/e(float, float)/call d", """
                            CraftEventFactory.entityDamage = this; // CraftBukkit
        """);
        source.insert("after EntityFallingBlock/e(float, float)/call d", """
                            CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.replace("after EntityFallingBlock/b(NBTTagCompound)/if", "tail EntityFallingBlock/b(NBTTagCompound)", """
                // PaperSpigot start - Add FallingBlock source location API
                if (sourceLoc != null) {
                    nbttagcompound.setInt("SourceLoc_x", sourceLoc.getBlockX());
                    nbttagcompound.setInt("SourceLoc_y", sourceLoc.getBlockY());
                    nbttagcompound.setInt("SourceLoc_z", sourceLoc.getBlockZ());
                }
                // PaperSpigot end
        """);
        source.replace("after EntityFallingBlock/a(NBTTagCompound)/if [5/5]", "tail EntityFallingBlock/a(NBTTagCompound)", """
                // PaperSpigot start - Add FallingBlock source location API
                if (nbttagcompound.hasKey("SourceLoc_x")) {
                    int srcX = nbttagcompound.getInt("SourceLoc_x");
                    int srcY = nbttagcompound.getInt("SourceLoc_y");
                    int srcZ = nbttagcompound.getInt("SourceLoc_z");
                    sourceLoc = new org.bukkit.Location(world.getWorld(), srcX, srcY, srcZ);
                }
                // PaperSpigot end
        """);
        source.insert("tail EntityFallingBlock", """

            // PaperSpigot start - Fix cannons
            @Override
            public double f(double d0, double d1, double d2) {
                if (!world.paperSpigotConfig.fixCannons) return super.f(d0, d1, d2);

                double d3 = this.locX - d0;
                double d4 = this.locY + this.getHeadHeight() - d1;
                double d5 = this.locZ - d2;

                return (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            }

            @Override
            public float getHeadHeight() {
                return world.paperSpigotConfig.fixCannons ? this.length / 2 : super.getHeadHeight();
            }
            // PaperSpigot end
        """);
    }
}
