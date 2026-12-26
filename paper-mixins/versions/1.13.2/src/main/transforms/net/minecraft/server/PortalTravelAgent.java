package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PortalTravelAgent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.event.entity.EntityPortalExitEvent;
        import org.bukkit.util.Vector;
        // CraftBukkit end
        """);
        source.replace("after PortalTravelAgent/a", "before PortalTravelAgent/c", """
            public final WorldServer world; // Paper - private -> public
        """);
        source.replace("after PortalTravelAgent/a(Entity, float)/k", "after PortalTravelAgent/a(Entity, float)/flag1", """
                    // CraftBukkit start - Modularize end portal creation
                    BlockPosition created = this.createEndPortal(entity.locX, entity.locY, entity.locZ);
                    entity.setPositionRotation((double) created.getX(), (double) created.getY(), (double) created.getZ(), entity.yaw, 0.0F);
                    entity.motX = entity.motY = entity.motZ = 0.0D;
                }
            }

            // Split out from original a(Entity, double, double, double, float) method in order to enable being called from createPortal
            private BlockPosition createEndPortal(double x, double y, double z) {
                    int i = MathHelper.floor(x);
                    int j = MathHelper.floor(y) - 1;
                    int k = MathHelper.floor(z);
                    // CraftBukkit end
                    byte b0 = 1;
                    byte b1 = 0;

                    java.util.Collection<org.bukkit.block.Block> bukkitBlocks = new java.util.HashSet<>(); // Paper
                    java.util.Map<BlockPosition, IBlockData> nmsBlocks = new java.util.LinkedHashMap<>(); // Paper
        """);
        source.replace("PortalTravelAgent/a(Entity, float)/new BlockPosition", """
                                // Paper start
                                BlockPosition pos = new BlockPosition(k1, l1, i2);
                                nmsBlocks.put(pos, flag2 ? Blocks.OBSIDIAN.getBlockData() : Blocks.AIR.getBlockData());
                                bukkitBlocks.add(this.world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                                // Paper end
        """);
        source.replace("before PortalTravelAgent/a(Entity, float)/type_cast", "tail PortalTravelAgent/a(Entity, float)", """
                    // Paper start
                    org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent(bukkitBlocks, this.world.getWorld(), org.bukkit.event.world.PortalCreateEvent.CreateReason.OBC_DESTINATION);
                    if (event.callEvent()) {
                        nmsBlocks.forEach(this.world::setTypeUpdate);
                    }
                    // Paper end

                // CraftBukkit start
                return new BlockPosition(i, k, k);
        """);
        source.insert("before PortalTravelAgent/b(Entity, float)", """
            // use logic based on creation to verify end portal
            private BlockPosition findEndPortal(BlockPosition portal) {
                int i = portal.getX();
                int j = portal.getY() - 1;
                int k = portal.getZ();
                byte b0 = 1;
                byte b1 = 0;

                for (int l = -2; l <= 2; ++l) {
                    for (int i1 = -2; i1 <= 2; ++i1) {
                        for (int j1 = -1; j1 < 3; ++j1) {
                            int k1 = i + i1 * b0 + l * b1;
                            int l1 = j + j1;
                            int i2 = k + i1 * b1 - l * b0;
                            boolean flag = j1 < 0;

                            if (this.world.getType(new BlockPosition(k1, l1, i2)).getBlock() != (flag ? Blocks.OBSIDIAN : Blocks.AIR)) {
                                return null;
                            }
                        }
                    }
                }
                return new BlockPosition(i, j, k);
            }
            // CraftBukkit end

        """);
        source.replace("head PortalTravelAgent/b(Entity, float)", "before PortalTravelAgent/b(Entity, float)/d0", """
                // CraftBukkit start - Modularize portal search process and entity teleportation
                BlockPosition found = this.findPortal(entity.locX, entity.locY, entity.locZ, world.paperConfig.portalSearchRadius); // Paper - Configurable search radius
                if (found == null) {
                    return false;
                }

                Location exit = new Location(this.world.getWorld(), found.getX(), found.getY(), found.getZ(), f, entity.pitch);
                Vector velocity = entity.getBukkitEntity().getVelocity();
                this.adjustExit(entity, exit, velocity);
                entity.setPositionRotation(exit.getX(), exit.getY(), exit.getZ(), exit.getYaw(), exit.getPitch());
                if (entity.motX != velocity.getX() || entity.motY != velocity.getY() || entity.motZ != velocity.getZ()) {
                    entity.getBukkitEntity().setVelocity(velocity);
                }
                return true;
            }

            public BlockPosition findPortal(double x, double y, double z, int radius) {
                if (this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.THE_END) {
                    return this.findEndPortal(this.world.worldProvider.d());
                }
                // CraftBukkit end
        """);
        source.replace("after PortalTravelAgent/b(Entity, float)/d0", "after PortalTravelAgent/b(Entity, float)/j", """
                // CraftBukkit start
                int i = MathHelper.floor(x);
                int j = MathHelper.floor(z);
                // CraftBukkit end
        """);
        source.replace("PortalTravelAgent/b(Entity, float)/blockposition", """
                    BlockPosition blockposition = new BlockPosition(x, y, z); // CraftBukkit
        """);
        source.replace("PortalTravelAgent/b(Entity, float)/l", """
                    for (int l = -radius; l <= radius; ++l) {
        """);
        source.replace("PortalTravelAgent/b(Entity, float)/i1", """
                        for (int i1 = -radius; i1 <= radius; ++i1) {
        """);
        source.insert("after PortalTravelAgent/b(Entity, float)/if [5/9]", """
                    // CraftBukkit start - Move entity teleportation logic into exit
                    return (BlockPosition) object;
                } else {
                    return null;
                }
            }

            // Entity repositioning logic split out from original b method and combined with repositioning logic for The End from original a method
            public void adjustExit(Entity entity, Location position, Vector velocity) {
                Location from = position.clone();
                Vector before = velocity.clone();
                BlockPosition object = new BlockPosition(position.getBlockX(), position.getBlockY(), position.getBlockZ());
                float f = position.getYaw();

                if (this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.THE_END || entity.getBukkitEntity().getWorld().getEnvironment() == org.bukkit.World.Environment.THE_END || entity.getPortalOffset() == null) {
                    // entity.setPositionRotation((double) i, (double) j, (double) k, entity.yaw, 0.0F);
                    // entity.motX = entity.motY = entity.motZ = 0.0D;
                    position.setPitch(0.0F);
                    velocity.setX(0);
                    velocity.setY(0);
                    velocity.setZ(0);
                } else {
                    // CraftBukkit end
        """);
        source.insert("before PortalTravelAgent/b(Entity, float)/if [7/11]", """
                    // Paper start - Prevent portal suffocation (and therefore getting teleported up in an attempt to avoid it)
                    // Based on work by CarpetMod - Licensed GPL-3.0
                    double offset = (1.0D - entity.getPortalOffset().x) * (double) shapedetector_shapedetectorcollection.getWidth() * (double) shapedetector_shapedetectorcollection.getFacing().rotateY().getAxisDirection().getOffset();
                    double adjustedRadius = 1.02 * entity.width / 2;
                    if (adjustedRadius >= shapedetector_shapedetectorcollection.getWidth() - adjustedRadius) {
                        // entity wider than portal, place it in the middle
                        adjustedRadius = (double) shapedetector_shapedetectorcollection.getWidth() / 2 - 0.001;
                    }

                    if (offset >= 0) {
                        offset = MathHelper.clamp(offset, adjustedRadius, (double) shapedetector_shapedetectorcollection.getWidth() - adjustedRadius);
                    } else {
                        offset = MathHelper.clamp(offset, (double) -shapedetector_shapedetectorcollection.getWidth() + adjustedRadius, -adjustedRadius);
                    }

        """);
        source.replace("PortalTravelAgent/b(Entity, float)/plus [4/8]", """
                        d3 = d4 + offset;
        """);
        source.replace("PortalTravelAgent/b(Entity, float)/plus [5/8]", """
                        d2 = d4 + offset;
        """);
        source.insert("after PortalTravelAgent/b(Entity, float)/if [7/9]", """
                    // Paper end
        """);
        source.replace("before PortalTravelAgent/b(Entity, float)/d6", "after PortalTravelAgent/b(Entity, float)/d7", """
                    // CraftBukkit start
                    double d6 = velocity.getX();
                    double d7 = velocity.getZ();
                    // CraftBukkit end
        """);
        source.replace("before PortalTravelAgent/b(Entity, float)/plus [6/8]", "tail PortalTravelAgent/b(Entity, float)/block [10/21]", """
                    // CraftBukkit start - Adjust position and velocity instances instead of entity
                    velocity.setX(d6 * (double) f1 + d7 * (double) f4);
                    velocity.setZ(d6 * (double) f3 + d7 * (double) f2);
                    f = f - (float) (entity.getPortalDirection().opposite().get2DRotationValue() * 90) + (float) (shapedetector_shapedetectorcollection.getFacing().get2DRotationValue() * 90);
                    // entity.setPositionRotation(d2, d5, d3, entity.yaw, entity.pitch);
                    position.setX(d2);
                    position.setY(d5);
                    position.setZ(d3);
                    position.setYaw(f);
                }
                EntityPortalExitEvent event = new EntityPortalExitEvent(entity.getBukkitEntity(), from, position, before, velocity);
                this.world.getServer().getPluginManager().callEvent(event);
                Location to = event.getTo();
                if (event.isCancelled() || to == null || !entity.isAlive()) {
                    position.setX(from.getX());
                    position.setY(from.getY());
                    position.setZ(from.getZ());
                    position.setYaw(from.getYaw());
                    position.setPitch(from.getPitch());
                    velocity.copy(before);
        """);
        source.replace("head PortalTravelAgent/b(Entity, float)/block [21/21]", "tail PortalTravelAgent/b(Entity, float)/block [21/21]", """
                    position.setX(to.getX());
                    position.setY(to.getY());
                    position.setZ(to.getZ());
                    position.setYaw(to.getYaw());
                    position.setPitch(to.getPitch());
                    velocity.copy(event.getAfter()); // event.getAfter() will never be null, as setAfter() will cause an NPE if null is passed in
        """);
        source.insert("tail PortalTravelAgent/b(Entity, float)", """
                // CraftBukkit end
        """);
        source.replace("head PortalTravelAgent/a(Entity)", "before PortalTravelAgent/a(Entity)/d0", """
                // CraftBukkit start - Allow for portal creation to be based on coordinates instead of entity
                return this.createPortal(entity.locX, entity.locY, entity.locZ, 16);
            }

            public boolean createPortal(double x, double y, double z, int b0) {
                if (this.world.getWorld().getEnvironment() == org.bukkit.World.Environment.THE_END) {
                    createEndPortal(x, y, z);
                    return true;
                }
                // CraftBukkit end
        """);
        source.replace("after PortalTravelAgent/a(Entity)/d0", "after PortalTravelAgent/a(Entity)/k", """
                // CraftBukkit start
                int i = MathHelper.floor(x);
                int j = MathHelper.floor(y);
                int k = MathHelper.floor(z);
                // CraftBukkit end
        """);
        source.replace("head PortalTravelAgent/a(Entity)/block [2/34]", "after PortalTravelAgent/a(Entity)/plus [2/25]", """
                    d1 = (double) i2 + 0.5D - x; // CraftBukkit
        """);
        source.replace("head PortalTravelAgent/a(Entity)/block [3/34]", "after PortalTravelAgent/a(Entity)/plus [4/25]", """
                        d2 = (double) j2 + 0.5D - z; // CraftBukkit
        """);
        source.replace("PortalTravelAgent/a(Entity)/plus [9/25]", """
                                    d3 = (double) k2 + 0.5D - y; // CraftBukkit
        """);
        source.replace("head PortalTravelAgent/a(Entity)/block [15/34]", "after PortalTravelAgent/a(Entity)/plus [12/25]", """
                        d1 = (double) i2 + 0.5D - x; // CraftBukkit
        """);
        source.replace("head PortalTravelAgent/a(Entity)/block [16/34]", "after PortalTravelAgent/a(Entity)/plus [14/25]", """
                            d2 = (double) j2 + 0.5D - z; // CraftBukkit
        """);
        source.replace("PortalTravelAgent/a(Entity)/plus [19/25]", """
                                        d3 = (double) k2 + 0.5D - y; // CraftBukkit
        """);
        source.insert("before PortalTravelAgent/a(Entity)/if [10/11]", """
                java.util.Collection<org.bukkit.block.Block> bukkitBlocks = new java.util.HashSet<>(); // Paper
                java.util.Map<BlockPosition, IBlockData> nmsBlocks = new java.util.LinkedHashMap<>(); // Paper

        """);
        source.replace("before PortalTravelAgent/a(Entity)/call c [7/9]", "after PortalTravelAgent/a(Entity)/call setTypeUpdate", """
                                // Paper start
                                BlockPosition pos = new BlockPosition(j3, l3, i4);
                                nmsBlocks.put(pos, flag1 ? Blocks.OBSIDIAN.getBlockData() : Blocks.AIR.getBlockData());
                                bukkitBlocks.add(this.world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                                // Paper end
        """);
        source.replace("after PortalTravelAgent/a(Entity)/plus [24/25]", "tail PortalTravelAgent/a(Entity)/block [32/34]", """
                            // Paper start
                            BlockPosition pos = new BlockPosition(blockposition_mutableblockposition.getX(), blockposition_mutableblockposition.getY(), blockposition_mutableblockposition.getZ());
                            nmsBlocks.put(pos, Blocks.OBSIDIAN.getBlockData());
                            bukkitBlocks.add(this.world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                            // Paper end
        """);
        source.replace("PortalTravelAgent/a(Entity)/use iblockdata", """

                        // Paper start
                        BlockPosition pos = new BlockPosition(blockposition_mutableblockposition.getX(), blockposition_mutableblockposition.getY(), blockposition_mutableblockposition.getZ());
                        nmsBlocks.put(pos, iblockdata);
                        bukkitBlocks.add(this.world.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        // Paper end
        """);
        source.insert("after PortalTravelAgent/a(Entity)/block [33/34]", """

                // Paper start
                org.bukkit.event.world.PortalCreateEvent event = new org.bukkit.event.world.PortalCreateEvent(bukkitBlocks, this.world.getWorld(), org.bukkit.event.world.PortalCreateEvent.CreateReason.OBC_DESTINATION);
                if (event.callEvent()) {
                    nmsBlocks.forEach((pos, data) -> this.world.setTypeAndData(pos, data, 18)); // keep flag in sync with removed call above
                }
                // Paper end
        """);
    }
}
