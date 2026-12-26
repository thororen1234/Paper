package io.papermc.paper.transforms.net.minecraft.server.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTrackerEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access Iterator", """
        import java.util.HashSet;
        """);
        source.insert("before EntityTrackerEntry", """
        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerVelocityEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityTrackerEntry/e", "after EntityTrackerEntry/f", """
            private final Consumer<Packet<?>> f; private Consumer<Packet<?>> getPacketConsumer() { return f; } // Paper - OBFHELPER
        """);
        source.insert("after EntityTrackerEntry/r", """
            // CraftBukkit start
            final Set<EntityPlayer> trackedPlayers; // Paper - private -> package
            // Paper start
            private java.util.Map<EntityPlayer, Boolean> trackedPlayerMap = null;
        """);
        source.replace("before EntityTrackerEntry/<init>(WorldServer, Entity, int, boolean, Consumer<Packet<?>>)", "head EntityTrackerEntry/<init>(WorldServer, Entity, int, boolean, Consumer<Packet<?>>)", """
            /**
             * Requested in https://github.com/PaperMC/Paper/issues/1537 to allow intercepting packets
             */
            public void sendPlayerPacket(EntityPlayer player, Packet packet) {
                player.playerConnection.sendPacket(packet);
            }

            public EntityTrackerEntry(WorldServer worldserver, Entity entity, int i, boolean flag, Consumer<Packet<?>> consumer, java.util.Map<EntityPlayer, Boolean> trackedPlayers) {
                this(worldserver, entity, i, flag, consumer, trackedPlayers.keySet());
                trackedPlayerMap = trackedPlayers;
            }

            public EntityTrackerEntry(WorldServer worldserver, Entity entity, int i, boolean flag, Consumer<Packet<?>> consumer, Set<EntityPlayer> trackedPlayers) {
                // Paper end
                this.trackedPlayers = trackedPlayers;
                // CraftBukkit end
        """);
        source.insert("before EntityTrackerEntry/a()", """
            public final void tick() { this.a(); } // Paper - OBFHELPER
        """);
        source.replace("head EntityTrackerEntry/a()", "after EntityTrackerEntry/a()/list", """
                List<Entity> list = this.tracker.passengers; // Paper - do not copy list
        """);
        source.replace("after EntityTrackerEntry/a()/call equals", "after EntityTrackerEntry/a()/new PacketPlayOutMount", """
                    this.p = com.google.common.collect.ImmutableList.copyOf(list); // Paper - only copy list if something has changed
                    this.broadcastIncludingSelf(new PacketPlayOutMount(this.tracker)); // CraftBukkit
        """);
        source.replace("before EntityTrackerEntry/a()/if [2/19]", "before EntityTrackerEntry/a()/entityitemframe", """
                if (this.tracker instanceof EntityItemFrame /*&& this.tickCounter % 10 == 0*/) { // CraftBukkit - Moved below, should always enter this block
        """);
        source.replace("before EntityTrackerEntry/a()/if [3/19]", "before EntityTrackerEntry/a()/worldmap", """
                    if (this.tickCounter % 10 == 0 && itemstack.getItem() instanceof ItemWorldMap) { // CraftBukkit - Moved this.tickCounter % 10 logic here so item frames do not enter the other blocks
        """);
        source.replace("after EntityTrackerEntry/a()/worldmap", "after EntityTrackerEntry/a()/iterator", """
                        Iterator iterator = this.trackedPlayers.iterator(); // CraftBukkit
        """);
        source.replace("before EntityTrackerEntry/a()/vec3d", "after EntityTrackerEntry/a()/flag1", """
                        // Paper start - reduce allocation of Vec3D here
                        double vec3d_dx = this.tracker.locX() - 2.44140625E-4D*(this.xLoc);
                        double vec3d_dy = this.tracker.locY() - 2.44140625E-4D*(this.yLoc);
                        double vec3d_dz = this.tracker.locZ() - 2.44140625E-4D*(this.zLoc);
                        boolean flag1 = (vec3d_dx * vec3d_dx + vec3d_dy * vec3d_dy + vec3d_dz * vec3d_dz) >= 7.62939453125E-6D;
                        // Paper end - reduce allocation of Vec3D here
        """);
        source.insert("before EntityTrackerEntry/a()/if [8/19]", """
                        // CraftBukkit start - Code moved from below
                        if (flag2) {
                            this.d();
                        }

                        if (flag3) {
                            this.yRot = i;
                            this.xRot = j;
                        }
                        // CraftBukkit end

        """);
        source.replace("before EntityTrackerEntry/a()/k", "after EntityTrackerEntry/a()/i1", """
                            // Paper start - remove allocation of Vec3D here
                            long k = PacketPlayOutEntity.a(vec3d_dx);
                            long l = PacketPlayOutEntity.a(vec3d_dy);
                            long i1 = PacketPlayOutEntity.a(vec3d_dz);
                            // Paper end - remove allocation of Vec3D here
        """);
        source.replace("head EntityTrackerEntry/a()/block [20/24]", "tail EntityTrackerEntry/a()/block [20/24]", """
                            // paper start
                            if (trackedPlayerMap == null || packet1 instanceof PacketPlayOutEntityTeleport) {
                                this.f.accept((packet1));
                            } else {
                                PacketPlayOutEntityTeleport teleportPacket = null;

                                for (java.util.Map.Entry<EntityPlayer, Boolean> viewer : trackedPlayerMap.entrySet()) {
                                    if (viewer.getValue()) {
                                        viewer.setValue(false);
                                        if (teleportPacket == null) {
                                            teleportPacket = new PacketPlayOutEntityTeleport(this.tracker);
                                        }
                                        sendPlayerPacket(viewer.getKey(), teleportPacket);
                                    } else {
                                        sendPlayerPacket(viewer.getKey(), packet1);
                                    }
                                }
                            }
                            // Paper end
        """);
        source.insert("before EntityTrackerEntry/a()/if [16/19]", """
                        /* CraftBukkit start - Code moved up
        """);
        source.insert("after EntityTrackerEntry/a()/if [16/18]", """
                        // CraftBukkit end */
        """);
        source.replace("EntityTrackerEntry/a()/call broadcastIncludingSelf", """
                    // CraftBukkit start - Create PlayerVelocity event
                    boolean cancelled = false;

                    if (this.tracker instanceof EntityPlayer) {
                        Player player = (Player) this.tracker.getBukkitEntity();
                        org.bukkit.util.Vector velocity = player.getVelocity();

                        PlayerVelocityEvent event = new PlayerVelocityEvent(player, velocity.clone());
                        this.tracker.world.getServer().getPluginManager().callEvent(event);

                        if (event.isCancelled()) {
                            cancelled = true;
                        } else if (!velocity.equals(event.getVelocity())) {
                            player.setVelocity(event.getVelocity());
                        }
                    }

                    if (!cancelled) {
                        this.broadcastIncludingSelf(new PacketPlayOutEntityVelocity(this.tracker));
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityTrackerEntry/b(EntityPlayer)/call a", """
                this.a(playerconnection::sendPacket, entityplayer); // CraftBukkit - add player
        """);
        source.replace("before EntityTrackerEntry/a(Consumer<Packet<?>>)", "head EntityTrackerEntry/a(Consumer<Packet<?>>)", """
            public void a(Consumer<Packet<?>> consumer, EntityPlayer entityplayer) { // CraftBukkit - add player
        """);
        source.replace("EntityTrackerEntry/a(Consumer<Packet<?>>)/plus", """
                    // CraftBukkit start - Remove useless error spam, just return
                    // EntityTrackerEntry.LOGGER.warn("Fetching packet for removed entity " + this.tracker);
                    return;
                    // CraftBukkit end
        """);
        source.insert("after EntityTrackerEntry/a(Consumer<Packet<?>>)/call b", """

                    // CraftBukkit start - If sending own attributes send scaled health instead of current maximum health
                    if (this.tracker.getId() == entityplayer.getId()) {
                        ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(collection, false);
                    }
                    // CraftBukkit end
        """);
        source.insert("after EntityTrackerEntry/a(Consumer<Packet<?>>)/if [9/14]", """
                    ((EntityLiving) this.tracker).updateEquipment(); // CraftBukkit - SPIGOT-3789: sync again immediately after sending
        """);
        source.insert("after EntityTrackerEntry/a(Consumer<Packet<?>>)/if [7/14]", """

                // CraftBukkit start - Fix for nonsensical head yaw
                this.headYaw = MathHelper.d(this.tracker.getHeadRotation() * 256.0F / 360.0F);
                consumer.accept(new PacketPlayOutEntityHeadRotation(this.tracker, (byte) headYaw));
                // CraftBukkit end
        """);
        source.replace("EntityTrackerEntry/a(Consumer<Packet<?>>)/call getPassengers", """
                if (!this.tracker.passengers.isEmpty()) { // Paper - do not create copy of list
        """);
        source.insert("after EntityTrackerEntry/c()/call isEmpty", """
                        // CraftBukkit start - Send scaled max health
                        if (this.tracker instanceof EntityPlayer) {
                            ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(set, false);
                        }
                        // CraftBukkit end
        """);
        source.insert("before EntityTrackerEntry/broadcastIncludingSelf(Packet<?>)", """
            // Paper start - Add broadcast method
            void broadcast(Packet<?> packet) {
                this.getPacketConsumer().accept(packet);
            }
            // Paper end

        """);
    }
}
