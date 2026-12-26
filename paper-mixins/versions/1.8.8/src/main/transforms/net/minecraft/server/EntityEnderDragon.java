package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access List", """

        // CraftBukkit start
        import org.bukkit.block.BlockState;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.craftbukkit.util.BlockStateListPopulator;
        import org.bukkit.event.entity.EntityCreatePortalEvent;
        import org.bukkit.event.entity.EntityExplodeEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.Bukkit;
        // CraftBukkit end
        """);
        source.insert("after EntityEnderDragon/bz", """
            private Explosion explosionSource = new Explosion(null, this, Double.NaN, Double.NaN, Double.NaN, Float.NaN, true, true); // CraftBukkit - reusable source for CraftTNTPrimed.getSource()
        """);
        source.insert("before EntityEnderDragon/n()/call explosion", """
                            CraftEventFactory.entityDamage = this.bz; // CraftBukkit
        """);
        source.insert("after EntityEnderDragon/n()/call explosion", """
                            CraftEventFactory.entityDamage = null; // CraftBukkit
        """);
        source.replace("EntityEnderDragon/n()/plus", """
                        // CraftBukkit start
                        EntityRegainHealthEvent event = new EntityRegainHealthEvent(this.getBukkitEntity(), 1.0D, EntityRegainHealthEvent.RegainReason.ENDER_CRYSTAL);
                        this.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            this.setHealth((float) (this.getHealth() + event.getAmount()));
                        }
                        // CraftBukkit end
        """);
        source.replace("after EntityEnderDragon/cf()/equal_to", "after EntityEnderDragon/cf()/call get", """
                    // CraftBukkit start
                    Entity target = (Entity) this.world.players.get(this.random.nextInt(this.world.players.size()));
                    EntityTargetEvent event = new EntityTargetEvent(this.getBukkitEntity(), target.getBukkitEntity(), EntityTargetEvent.TargetReason.RANDOM_TARGET);
                    this.world.getServer().getPluginManager().callEvent(event);

                    if (!event.isCancelled()) {
                        if (event.getTarget() == null) {
                            this.target = null;
                        } else {
                            this.target = ((org.bukkit.craftbukkit.entity.CraftEntity) event.getTarget()).getHandle();
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("before EntityEnderDragon/b(AxisAlignedBB)/k1", """
                // CraftBukkit start - Create a list to hold all the destroyed blocks
                List<org.bukkit.block.Block> destroyedBlocks = new java.util.ArrayList<org.bukkit.block.Block>();
                org.bukkit.craftbukkit.CraftWorld craftWorld = this.world.getWorld();
                // CraftBukkit end

        """);
        source.replace("EntityEnderDragon/b(AxisAlignedBB)/call setAir", """
                                    // CraftBukkit start - Add blocks to list rather than destroying them
                                    // flag1 = this.world.setAir(new BlockPosition(blockposition)) || flag1;
                                    flag1 = true;
                                    destroyedBlocks.add(craftWorld.getBlockAt(k1, l1, i2));
                                    // CraftBukkit end
        """);
        source.insert("before EntityEnderDragon/b(AxisAlignedBB)/d0", """
                    // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
                    org.bukkit.entity.Entity bukkitEntity = this.getBukkitEntity();
                    EntityExplodeEvent event = new EntityExplodeEvent(bukkitEntity, bukkitEntity.getLocation(), destroyedBlocks, 0F);
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        // This flag literally means 'Dragon hit something hard' (Obsidian, White Stone or Bedrock) and will cause the dragon to slow down.
                        // We should consider adding an event extension for it, or perhaps returning true if the event is cancelled.
                        return flag;
                    } else if (event.getYield() == 0F) {
                        // Yield zero ==> no drops
                        for (org.bukkit.block.Block block : event.blockList()) {
                            this.world.setAir(new BlockPosition(block.getX(), block.getY(), block.getZ()));
                        }
                    } else {
                        for (org.bukkit.block.Block block : event.blockList()) {
                            org.bukkit.Material blockId = block.getType();
                            if (blockId == org.bukkit.Material.AIR) {
                                continue;
                            }

                            int blockX = block.getX();
                            int blockY = block.getY();
                            int blockZ = block.getZ();

                            Block nmsBlock = org.bukkit.craftbukkit.util.CraftMagicNumbers.getBlock(blockId);
                            if (nmsBlock.a(explosionSource)) {
                                nmsBlock.dropNaturally(this.world, new BlockPosition(blockX, blockY, blockZ), nmsBlock.fromLegacyData(block.getData()), event.getYield(), 0);
                            }
                            nmsBlock.wasExploded(world, new BlockPosition(blockX, blockY, blockZ), explosionSource);

                            this.world.setAir(new BlockPosition(blockX, blockY, blockZ));
                        }
                    }
                    // CraftBukkit end
        """);
        source.insert("head EntityEnderDragon/aZ()", """
                if (this.dead) return; // CraftBukkit - can't kill what's already dead
        """);
        source.replace("after EntityEnderDragon/aZ()/remainder", "after EntityEnderDragon/aZ()/assignment [1/5]", """
                        i = this.expToDrop / 12; // CraftBukkit - drop experience as dragon falls from sky. use experience drop from death event. This is now set in getExpReward()
        """);
        source.replace("head EntityEnderDragon/aZ()/block [6/9]", "tail EntityEnderDragon/aZ()/block [6/9]", """
                        // CraftBukkit start - Use relative location for far away sounds
                        // this.world.a(1018, new BlockPosition(this), 0);
                        int viewDistance = ((WorldServer) this.world).getServer().getViewDistance() * 16;
                        for (EntityPlayer player : (List<EntityPlayer>) MinecraftServer.getServer().getPlayerList().players) {
                            double deltaX = this.locX - player.locX;
                            double deltaZ = this.locZ - player.locZ;
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            if ( world.spigotConfig.dragonDeathSoundRadius > 0 && distanceSquared > world.spigotConfig.dragonDeathSoundRadius * world.spigotConfig.dragonDeathSoundRadius ) continue; // Spigot
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1018, new BlockPosition((int) relativeX, (int) this.locY, (int) relativeZ), 0, true));
                            } else {
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1018, new BlockPosition((int) this.locX, (int) this.locY, (int) this.locZ), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        source.replace("head EntityEnderDragon/aZ()/block [8/9]", "after EntityEnderDragon/aZ()/assignment [4/5]", """
                        i = this.expToDrop - (10 * this.expToDrop / 12); // CraftBukkit - drop the remaining experience
        """);
        source.insert("before EntityEnderDragon/a(BlockPosition)/i", """
                // CraftBukkit start - Replace any "this.world" in the following with just "world"!
                BlockStateListPopulator world = new BlockStateListPopulator(this.world.getWorld());

        """);
        source.replace("head EntityEnderDragon/a(BlockPosition)/block [7/10]", "tail EntityEnderDragon/a(BlockPosition)/block [7/10]", """
                                        world.setTypeUpdate(blockposition1, Blocks.BEDROCK.getBlockData());
        """);
        source.replace("EntityEnderDragon/a(BlockPosition)/access AIR", """
                                    world.setTypeUpdate(blockposition1, Blocks.AIR.getBlockData());
        """);
        source.replace("head EntityEnderDragon/a(BlockPosition)/block [9/10]", "tail EntityEnderDragon/a(BlockPosition)/block [9/10]", """
                                    world.setTypeUpdate(blockposition1, Blocks.BEDROCK.getBlockData());
        """);
        source.replace("EntityEnderDragon/a(BlockPosition)/access END_PORTAL", """
                                    world.setTypeUpdate(blockposition1, Blocks.END_PORTAL.getBlockData());
        """);
        source.replace("before EntityEnderDragon/a(BlockPosition)/call getBlockData [5/13]", "before EntityEnderDragon/a(BlockPosition)/blockposition2", """
                world.setTypeUpdate(blockposition, Blocks.BEDROCK.getBlockData());
                world.setTypeUpdate(blockposition.up(), Blocks.BEDROCK.getBlockData());
        """);
        source.replace("before EntityEnderDragon/a(BlockPosition)/call getBlockData [7/13]", "tail EntityEnderDragon/a(BlockPosition)", """
                world.setTypeUpdate(blockposition2, Blocks.BEDROCK.getBlockData());
                world.setTypeUpdate(blockposition2.west(), Blocks.TORCH.getBlockData().set(BlockTorch.FACING, EnumDirection.EAST));
                world.setTypeUpdate(blockposition2.east(), Blocks.TORCH.getBlockData().set(BlockTorch.FACING, EnumDirection.WEST));
                world.setTypeUpdate(blockposition2.north(), Blocks.TORCH.getBlockData().set(BlockTorch.FACING, EnumDirection.SOUTH));
                world.setTypeUpdate(blockposition2.south(), Blocks.TORCH.getBlockData().set(BlockTorch.FACING, EnumDirection.NORTH));
                world.setTypeUpdate(blockposition.up(3), Blocks.BEDROCK.getBlockData());
                world.setTypeUpdate(blockposition.up(4), Blocks.DRAGON_EGG.getBlockData());

                EntityCreatePortalEvent event = new EntityCreatePortalEvent((org.bukkit.entity.LivingEntity) this.getBukkitEntity(), java.util.Collections.unmodifiableList(world.getList()), org.bukkit.PortalType.ENDER);
                this.world.getServer().getPluginManager().callEvent(event);

                if (!event.isCancelled()) {
                    for (BlockState state : event.getBlocks()) {
                        state.update(true);
                    }
                } else {
                    for (BlockState state : event.getBlocks()) {
                        PacketPlayOutBlockChange packet = new PacketPlayOutBlockChange(this.world, new BlockPosition(state.getX(), state.getY(), state.getZ()));
                        for (Iterator it = this.world.players.iterator(); it.hasNext();) {
                            EntityHuman entity = (EntityHuman) it.next();
                            if (entity instanceof EntityPlayer) {
                                ((EntityPlayer) entity).playerConnection.sendPacket(packet);
                            }
                        }
                    }
                }
                // CraftBukkit end
        """);
        source.insert("tail EntityEnderDragon", """

            // CraftBukkit start
            public int getExpReward() {
                // This value is equal to the amount of experience dropped while falling from the sky (10 * 1000)
                // plus what is dropped when the dragon hits the ground (2000)
                return 12000;
            }
            // CraftBukkit end
        """);
    }
}
