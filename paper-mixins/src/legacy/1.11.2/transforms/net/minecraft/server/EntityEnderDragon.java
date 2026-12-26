package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityEnderDragon implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """
        // CraftBukkit start
        import org.bukkit.event.entity.EntityExplodeEvent;
        import org.bukkit.event.entity.EntityRegainHealthEvent;
        // CraftBukkit end
        """);
        source.insert("before EntityEnderDragon", """
        // PAIL: Fixme
        """);
        source.insert(
            //? if >= 1.12.2 {
            "after EntityEnderDragon/bQ",
            //?} else {
            /*"after EntityEnderDragon/bP",
            *///?}
            """
            private Explosion explosionSource = new Explosion(null, this, Double.NaN, Double.NaN, Double.NaN, Float.NaN, true, true); // CraftBukkit - reusable source for CraftTNTPrimed.getSource()
        """);
        source.replace("before EntityEnderDragon/n()/if [14/21]", "head EntityEnderDragon/n()/block [20/31]", """
                            if (vec3d != null && idragoncontroller.getControllerPhase() != DragonControllerPhase.k) { // CraftBukkit - Don't move when hovering // PAIL: rename
        """);
        source.replace(
            //? if >= 1.12.2 {
            "EntityEnderDragon/dg()/plus",
            //?} else {
            /*"EntityEnderDragon/dc()/plus",
            *///?}
            """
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
                org.bukkit.craftbukkit.CraftWorld craftWorld = this.world.getWorld();
                // CraftBukkit end
        """);
        source.replace("EntityEnderDragon/b(AxisAlignedBB)/call setAir", """
                                        // CraftBukkit start - Add blocks to list rather than destroying them
                                        // flag1 = this.world.setAir(blockposition) || flag1;
                                        flag1 = true;
                                        destroyedBlocks.add(craftWorld.getBlockAt(k1, l1, i2));
                                        // CraftBukkit end
        """);
        source.insert("after EntityEnderDragon/b(AxisAlignedBB)/block [2/12]", """

                // CraftBukkit start - Set off an EntityExplodeEvent for the dragon exploding all these blocks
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
        source.replace(
            //? if >= 1.12.2 {
            "EntityEnderDragon/bO()/new BlockPosition",
            //?} else {
            /*"EntityEnderDragon/bG()/new BlockPosition",
            *///?}
            """
                        // CraftBukkit start - Use relative location for far away sounds
                        // this.world.a(1028, new BlockPosition(this), 0);
                        // Paper start
                        //int viewDistance = ((WorldServer) this.world).spigotConfig.viewDistance * 16; // Paper - updated to use worlds actual view distance incase we have to uncomment this due to removal of player view distance API
                        for (EntityHuman human : world.players) {
                            EntityPlayer player = (EntityPlayer) human;
                            int viewDistance = player.getViewDistance();
                            // Paper end
                            double deltaX = this.locX - player.locX;
                            double deltaZ = this.locZ - player.locZ;
                            double distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                            if ( world.spigotConfig.dragonDeathSoundRadius > 0 && distanceSquared > world.spigotConfig.dragonDeathSoundRadius * world.spigotConfig.dragonDeathSoundRadius ) continue; // Spigot
                            if (distanceSquared > viewDistance * viewDistance) {
                                double deltaLength = Math.sqrt(distanceSquared);
                                double relativeX = player.locX + (deltaX / deltaLength) * viewDistance;
                                double relativeZ = player.locZ + (deltaZ / deltaLength) * viewDistance;
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1028, new BlockPosition((int) relativeX, (int) this.locY, (int) relativeZ), 0, true));
                            } else {
                                player.playerConnection.sendPacket(new PacketPlayOutWorldEvent(1028, new BlockPosition((int) this.locX, (int) this.locY, (int) this.locZ), 0, true));
                            }
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.12.2 {
        source.replace("EntityEnderDragon/a(int)/call addEntity", """
                    this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, org.bukkit.entity.ExperienceOrb.SpawnReason.ENTITY_DEATH, this.killer, this)); // Paper
        """);
        //?}
    }
}
