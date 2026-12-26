package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityTrackerEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import org.bukkit.entity.Player;
        import org.bukkit.event.player.PlayerVelocityEvent;
        // CraftBukkit end
        """);
        source.replace("after EntityTrackerEntry/b", "after EntityTrackerEntry/trackedPlayers", """
            // Paper start
            // Replace trackedPlayers Set with a Map. The value is true until the player receives
            // their first update (which is forced to have absolute coordinates), false afterward.
            public java.util.Map<EntityPlayer, Boolean> trackedPlayerMap = new java.util.HashMap<EntityPlayer, Boolean>();
            public Set<EntityPlayer> trackedPlayers = trackedPlayerMap.keySet();
            // Paper end
        """);
        source.insert("head EntityTrackerEntry/<init>(Entity, int, int, int, boolean)", """
                entity.tracker = this; // Paper
        """);
        //? if >= 1.11.2 {
        source.replace("EntityTrackerEntry/track(List<EntityHuman>)/new PacketPlayOutMount", """
                    this.broadcastIncludingSelf(new PacketPlayOutMount(this.tracker)); // CraftBukkit
        """);
        //?}
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/if [3/21]", "before EntityTrackerEntry/track(List<EntityHuman>)/entityitemframe", """
                // PAIL : rename
                if (this.tracker instanceof EntityItemFrame && this.a % 20 == 0) { // Paper
        """);
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/use ItemWorldMap", "before EntityTrackerEntry/track(List<EntityHuman>)/worldmap", """
                    if (itemstack != null && itemstack.getItem() instanceof ItemWorldMap) { // Paper - moved back up
        """);
        source.replace("after EntityTrackerEntry/track(List<EntityHuman>)/worldmap", "after EntityTrackerEntry/track(List<EntityHuman>)/iterator", """
                        Iterator iterator = this.trackedPlayers.iterator(); // CraftBukkit
        """);
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/if [9/21]", "before EntityTrackerEntry/track(List<EntityHuman>)/less_than", """
                        if (this.a > 0 || this.tracker instanceof EntityArrow) { // Paper - Moved up
                        // CraftBukkit start - Code moved from below
                        if (flag1) {
                            this.xLoc = k;
                            this.yLoc = l;
                            this.zLoc = i1;
                        }

                        if (flag2) {
                            this.yRot = j1;
                            this.xRot = k1;
                        }
                        // CraftBukkit end

        """);
        source.insert("before EntityTrackerEntry/track(List<EntityHuman>)/call c", """
                                // CraftBukkit start - Refresh list of who can see a player before sending teleport packet
                                if (this.tracker instanceof EntityPlayer) {
                                    this.scanPlayers(new java.util.ArrayList(this.trackedPlayers));
                                }
                                // CraftBukkit end
        """);
        source.replace("head EntityTrackerEntry/track(List<EntityHuman>)/block [22/26]", "tail EntityTrackerEntry/track(List<EntityHuman>)/block [22/26]", """
                            // Paper start - ensure fresh viewers get an absolute position on their first update,
                            // since we can't be certain what position they received in the spawn packet.
                            if (object instanceof PacketPlayOutEntityTeleport) {
                                this.broadcast((Packet) object);
                            } else {
                                PacketPlayOutEntityTeleport teleportPacket = null;

                                for (java.util.Map.Entry<EntityPlayer, Boolean> viewer : trackedPlayerMap.entrySet()) {
                                    if (viewer.getValue()) {
                                        viewer.setValue(false);
                                        if (teleportPacket == null) {
                                            teleportPacket = new PacketPlayOutEntityTeleport(this.tracker);
                                        }
                                        viewer.getKey().playerConnection.sendPacket(teleportPacket);
                                    } else {
                                        viewer.getKey().playerConnection.sendPacket((Packet) object);
                                    }
                                }
                            }
                            // Paper end
        """);
        source.insert("before EntityTrackerEntry/track(List<EntityHuman>)/if [18/21]", """
                        /* CraftBukkit start - Code moved up
        """);
        source.insert("after EntityTrackerEntry/track(List<EntityHuman>)/if [18/20]", """
                        // CraftBukkit end */
        """);
        source.replace("EntityTrackerEntry/track(List<EntityHuman>)/call broadcastIncludingSelf", """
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
        source.insert("after EntityTrackerEntry/d()/call isEmpty", """
                        // CraftBukkit start - Send scaled max health
                        if (this.tracker instanceof EntityPlayer) {
                            ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(set, false);
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityTrackerEntry/updatePlayer(EntityPlayer)", """
                org.spigotmc.AsyncCatcher.catchOp( "player tracker update"); // Spigot
        """);
        source.replace("before EntityTrackerEntry/updatePlayer(EntityPlayer)/call add", "before EntityTrackerEntry/updatePlayer(EntityPlayer)/packet", """
                            // CraftBukkit start - respect vanish API
                            if (this.tracker instanceof EntityPlayer) {
                                Player player = ((EntityPlayer) this.tracker).getBukkitEntity();
                                if (!entityplayer.getBukkitEntity().canSee(player)) {
                                    return;
                                }
                            }

                            entityplayer.removeQueue.remove(Integer.valueOf(this.tracker.getId()));
                            // CraftBukkit end
                            this.trackedPlayerMap.put(entityplayer, true); // Paper
        """);
        source.insert("after EntityTrackerEntry/updatePlayer(EntityPlayer)/collection", """

                                // CraftBukkit start - If sending own attributes send scaled health instead of current maximum health
                                if (this.tracker.getId() == entityplayer.getId()) {
                                    ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(collection, false);
                                }
                                // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.11.2 {
            "before EntityTrackerEntry/updatePlayer(EntityPlayer)/if [13/16]",
            //?} else {
            /*"before EntityTrackerEntry/updatePlayer(EntityPlayer)/if [13/14]",
            *///?}
            """
                            // CraftBukkit start - Fix for nonsensical head yaw
                            this.headYaw = MathHelper.d(this.tracker.getHeadRotation() * 256.0F / 360.0F);
                            this.broadcast(new PacketPlayOutEntityHeadRotation(this.tracker, (byte) headYaw));
                            // CraftBukkit end

        """);
        source.insert(
            //? if >= 1.11.2 {
            "tail EntityTrackerEntry/updatePlayer(EntityPlayer)/block [4/19]",
            //?} else {
            /*"tail EntityTrackerEntry/updatePlayer(EntityPlayer)/block [4/17]",
            *///?}
            """
                            updatePassengers(entityplayer); // Paper
        """);
        source.insert(
            //? if >= 1.11.2 {
            "tail EntityTrackerEntry/updatePlayer(EntityPlayer)/block [19/19]",
            //?} else {
            /*"tail EntityTrackerEntry/updatePlayer(EntityPlayer)/block [17/17]",
            *///?}
            """
                        updatePassengers(entityplayer); // Paper
        """);
        source.insert("head EntityTrackerEntry/c(EntityPlayer)", """
                // Paper start
                if (tracker.isPassenger()) {
                    return isTrackedBy(tracker.getVehicle(), entityplayer);
                } else if (hasPassengerInRange(tracker, entityplayer)) {
                    return true;
                }

                return isInRangeOfPlayer(entityplayer);
            }
            private static boolean hasPassengerInRange(Entity entity, EntityPlayer entityplayer) {
                if (!entity.isVehicle()) {
                    return false;
                }
                for (Entity passenger : entity.passengers) {
                    if (passenger.tracker != null && passenger.tracker.isInRangeOfPlayer(entityplayer)) {
                        return true;
                    }
                    if (passenger.isVehicle()) {
                        if (hasPassengerInRange(passenger, entityplayer)) {
                            return true;
                        }
                    }
                }
                return false;
            }
            private static boolean isTrackedBy(Entity entity, EntityPlayer entityplayer) {
                return entity == entityplayer || entity.tracker != null && entity.tracker.trackedPlayers.contains(entityplayer);
            }
            private void updatePassengers(EntityPlayer player) {
                if (tracker.isVehicle()) {
                    tracker.passengers.forEach((e) -> {
                        if (e.tracker != null) {
                            e.tracker.updatePlayer(player);
                        }
                    });
                    player.playerConnection.sendPacket(new PacketPlayOutMount(this.tracker));
                }
            }
            private boolean isInRangeOfPlayer(EntityPlayer entityplayer) {
                // Paper end
        """);
        source.replace("EntityTrackerEntry/e()/call warn", """
                    // CraftBukkit start - Remove useless error spam, just return
                    // EntityTrackerEntry.d.warn("Fetching addPacket for removed entity");
                    return null;
                    // CraftBukkit end
        """);
        source.insert("head EntityTrackerEntry/clear(EntityPlayer)", """
                org.spigotmc.AsyncCatcher.catchOp( "player tracker clear"); // Spigot
        """);
        source.insert("tail EntityTrackerEntry/clear(EntityPlayer)/block [2/2]", """
                    updatePassengers(entityplayer); // Paper
        """);
    }
}
