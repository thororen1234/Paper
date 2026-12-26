package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityEnderDragon", """
        // CraftBukkit start
        import net.minecraft.world.item.ItemStack;
        import net.minecraft.world.level.Explosion;
        import net.minecraft.world.level.block.entity.TileEntity;
        import net.minecraft.world.level.storage.loot.LootTableInfo;
        import net.minecraft.world.level.storage.loot.parameters.LootContextParameters;
        import org.bukkit.craftbukkit.block.CraftBlock;
        import org.bukkit.event.entity.EntityExplodeEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        // CraftBukkit end
        import com.destroystokyo.paper.event.block.TNTPrimeEvent; // Paper - TNTPrimeEvent

        """);
        source.insert("after EntityEnderDragon/bL", """
            private Explosion explosionSource = new Explosion(null, this, null, null, Double.NaN, Double.NaN, Double.NaN, Float.NaN, true, Explosion.Effect.DESTROY); // CraftBukkit - reusable source for CraftTNTPrimed.getSource()
        """);
        source.replace("before EntityEnderDragon/movementTick()/if [14/22]", "head EntityEnderDragon/movementTick()/block [20/32]", """
                            if (vec3d1 != null && idragoncontroller.getControllerPhase() != DragonControllerPhase.HOVER) { // CraftBukkit - Don't move when hovering
        """);
        source.replace("EntityEnderDragon/eN()/plus", """
                        // CraftBukkit start
                        EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), 1.0F, EntityRegainHealthEvent.RegainReason.ENDER_CRYSTAL);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            this.setHealth((float) (this.getHealth() + event.getAmount()));
                        }
                        // CraftBukkit end
        """);
        source.insert("after EntityEnderDragon/b(AxisAlignedBB)/flag1", """
                // CraftBukkit start - Create a list to hold all the destroyed blocks
                List<org.bukkit.block.Block> destroyedBlocks = new java.util.ArrayList<org.bukkit.block.Block>();
                // CraftBukkit end
        """);
        source.replace("EntityEnderDragon/b(AxisAlignedBB)/call a", """
                                    // CraftBukkit start - Add blocks to list rather than destroying them
                                    // flag1 = this.world.a(blockposition, false) || flag1;
                                    flag1 = true;
                                    destroyedBlocks.add(CraftBlock.at(world, blockposition));
                                    // CraftBukkit end
        """);
        source.insert("after EntityEnderDragon/b(AxisAlignedBB)/block [2/9]", """

                // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
                // SPIGOT-4882: don't fire event if nothing hit
                if (!flag1) {
                    return flag;
                }

                org.bukkit.entity.Entity bukkitEntity = this.getBukkitEntity();
                EntityExplodeEvent event = new EntityExplodeEvent(bukkitEntity, bukkitEntity.getLocation(), destroyedBlocks, 0F);
                bukkitEntity.getServer().getPluginManager().callEvent(event);
                if (event.isCancelled()) {
                    // This flag literally means 'Dragon hit something hard' (Obsidian, White Stone or Bedrock) and will cause the dragon to slow down.
                    // We should consider adding an event extension for it, or perhaps returning true if the event is cancelled.
                    return flag;
                } else if (event.getYield() == 0F) {
                    // Yield zero ==> no drops
                    for (org.bukkit.block.Block block : event.blockList()) {
                        this.world.a(new BlockPosition(block.getX(), block.getY(), block.getZ()), false);
                    }
                } else {
                    for (org.bukkit.block.Block block : event.blockList()) {
                        org.bukkit.Material blockId = block.getType();
                        if (blockId.isAir()) {
                            continue;
                        }

                        CraftBlock craftBlock = ((CraftBlock) block);
                        BlockPosition blockposition = craftBlock.getPosition();

                        Block nmsBlock = craftBlock.getNMS().getBlock();
                        if (nmsBlock.a(explosionSource)) {
                            TileEntity tileentity = nmsBlock.isTileEntity() ? this.world.getTileEntity(blockposition) : null;
                            LootTableInfo.Builder loottableinfo_builder = (new LootTableInfo.Builder((WorldServer) this.world)).a(this.world.random).set(LootContextParameters.ORIGIN, Vec3D.a(blockposition)).set(LootContextParameters.TOOL, ItemStack.b).set(LootContextParameters.EXPLOSION_RADIUS, 1.0F / event.getYield()).setOptional(LootContextParameters.BLOCK_ENTITY, tileentity);

                            craftBlock.getNMS().a(loottableinfo_builder).forEach((itemstack) -> {
                                Block.a(world, blockposition, itemstack);
                            });
                            craftBlock.getNMS().dropNaturally((WorldServer) world, blockposition, ItemStack.b);
                        }
                        // Paper start - TNTPrimeEvent
                        org.bukkit.block.Block tntBlock = world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ());
                        if(!new TNTPrimeEvent(tntBlock, TNTPrimeEvent.PrimeReason.EXPLOSION, explosionSource.getSource().getBukkitEntity()).callEvent())
                            continue;
                        // Paper end
                        nmsBlock.wasExploded(world, blockposition, explosionSource);

                        this.world.a(blockposition, false);
                    }
                }
                // CraftBukkit end
        """);
        source.replace("after EntityEnderDragon/cU()/call isSilent", "after EntityEnderDragon/cU()/call getChunkCoordinates", """
                        // CraftBukkit start - Use relative location for far away sounds
                        // this.world.b(1028, this.getChunkCoordinates(), 0);
                        int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                        for (net.minecraft.server.level.EntityPlayer player : (List<net.minecraft.server.level.EntityPlayer>) ((WorldServer)world).getPlayers()) {
                            // final int viewDistance = player.getViewDistance(); // TODO apply view distance api patch
                            // Paper end
                            double deltaX = this.locX() - player.locX();
                            double deltaZ = this.locZ() - player.locZ();
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            if ( world.spigotConfig.dragonDeathSoundRadius > 0 && distanceSquared > world.spigotConfig.dragonDeathSoundRadius * world.spigotConfig.dragonDeathSoundRadius ) continue; // Spigot
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.locX() + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.locZ() + (deltaZ / deltaLength) * viewDistance;
                                player.playerConnection.sendPacket(new net.minecraft.network.protocol.game.PacketPlayOutWorldEvent(1028, new BlockPosition((int) relativeX, (int) this.locY(), (int) relativeZ), 0, true));
                            } else {
                                player.playerConnection.sendPacket(new net.minecraft.network.protocol.game.PacketPlayOutWorldEvent(1028, new BlockPosition((int) this.locX(), (int) this.locY(), (int) this.locZ()), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("EntityEnderDragon/a(int)/call locX", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY(), this.locZ(), j, org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.killer, this)); // Paper
        """);
        source.insert("tail EntityEnderDragon/saveData(NBTTagCompound)", """
                nbttagcompound.setInt("Paper.DeathTick", this.deathAnimationTicks); // Paper
        """);
        source.insert("after EntityEnderDragon/loadData(NBTTagCompound)/if", """
                this.deathAnimationTicks = nbttagcompound.getInt("Paper.DeathTick"); // Paper
        """);
    }
}
