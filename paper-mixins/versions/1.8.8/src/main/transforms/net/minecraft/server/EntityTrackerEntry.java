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
        source.replace("after EntityTrackerEntry/n", "after EntityTrackerEntry/trackedPlayers", """
            // PaperSpigot start
            // Replace trackedPlayers Set with a Map. The value is true until the player receives
            // their first update (which is forced to have absolute coordinates), false afterward.
            public java.util.Map<EntityPlayer, Boolean> trackedPlayerMap = new java.util.HashMap<EntityPlayer, Boolean>();
            public Set<EntityPlayer> trackedPlayers = trackedPlayerMap.keySet();
            // PaperSpigot end
        """);
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/if [3/20]", "before EntityTrackerEntry/track(List<EntityHuman>)/entityitemframe", """
                if (this.tracker instanceof EntityItemFrame /*&& this.m % 10 == 0*/) { // CraftBukkit - Moved below, should always enter this block
        """);
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/use ItemWorldMap", "before EntityTrackerEntry/track(List<EntityHuman>)/worldmap", """
                    if (this.m % 10 == 0 && itemstack != null && itemstack.getItem() instanceof ItemWorldMap) { // CraftBukkit - Moved this.m % 10 logic here so item frames do not enter the other blocks
        """);
        source.replace("after EntityTrackerEntry/track(List<EntityHuman>)/worldmap", "after EntityTrackerEntry/track(List<EntityHuman>)/iterator", """
                        Iterator iterator = this.trackedPlayers.iterator(); // CraftBukkit
        """);
        source.replace("before EntityTrackerEntry/track(List<EntityHuman>)/if [8/20]", "before EntityTrackerEntry/track(List<EntityHuman>)/less_than", """
                        if (this.m > 0 || this.tracker instanceof EntityArrow) { // PaperSpigot - Moved up
                            // CraftBukkit start - Code moved from below
                            if (flag) {
                                this.xLoc = i;
                                this.yLoc = j;
                                this.zLoc = k;
                            }

                            if (flag1) {
                                this.yRot = l;
                                this.xRot = i1;
                            }
                            // CraftBukkit end

        """);
        source.insert("before EntityTrackerEntry/track(List<EntityHuman>)/new PacketPlayOutEntityTeleport", """
                                // CraftBukkit start - Refresh list of who can see a player before sending teleport packet
                                if (this.tracker instanceof EntityPlayer) {
                                    this.scanPlayers(new java.util.ArrayList(this.trackedPlayers));
                                }
                                // CraftBukkit end
        """);
        source.replace("head EntityTrackerEntry/track(List<EntityHuman>)/block [19/25]", "tail EntityTrackerEntry/track(List<EntityHuman>)/block [19/25]", """
                            // PaperSpigot start - ensure fresh viewers get an absolute position on their first update,
                            // since we can't be certain what position they received in the spawn packet.
                            if (object instanceof PacketPlayOutEntityTeleport) {
                                this.broadcast((Packet) object);
                            } else {
                                PacketPlayOutEntityTeleport teleportPacket = null;

                                for (java.util.Map.Entry<EntityPlayer, Boolean> viewer : trackedPlayerMap.entrySet()) {
                                    if (viewer.getValue()) {
                                        viewer.setValue(false);
                                        if (teleportPacket == null) {
                                            teleportPacket = new PacketPlayOutEntityTeleport(this.tracker.getId(), i, j, k, (byte) l, (byte) i1, this.tracker.onGround);
                                        }
                                        viewer.getKey().playerConnection.sendPacket(teleportPacket);
                                    } else {
                                        viewer.getKey().playerConnection.sendPacket((Packet) object);
                                    }
                                }
                            }
                            // PaperSpigot end
        """);
        source.insert("before EntityTrackerEntry/track(List<EntityHuman>)/if [16/20]", """
                        /* CraftBukkit start - Code moved up
        """);
        source.insert("after EntityTrackerEntry/track(List<EntityHuman>)/if [16/19]", """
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
        source.insert("after EntityTrackerEntry/b()/call isEmpty", """
                        // CraftBukkit start - Send scaled max health
                        if (this.tracker instanceof EntityPlayer) {
                            ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(set, false);
                        }
                        // CraftBukkit end
        """);
        source.insert("head EntityTrackerEntry/updatePlayer(EntityPlayer)", """
                org.spigotmc.AsyncCatcher.catchOp( "player tracker update"); // Spigot
        """);
        source.replace("after EntityTrackerEntry/updatePlayer(EntityPlayer)/call e", "before EntityTrackerEntry/updatePlayer(EntityPlayer)/packet", """
                            // CraftBukkit start - respect vanish API
                            if (this.tracker instanceof EntityPlayer) {
                                Player player = ((EntityPlayer) this.tracker).getBukkitEntity();
                                if (!entityplayer.getBukkitEntity().canSee(player)) {
                                    return;
                                }
                            }

                            entityplayer.removeQueue.remove(Integer.valueOf(this.tracker.getId()));
                            // CraftBukkit end
                            this.trackedPlayerMap.put(entityplayer, true); // PaperBukkit
        """);
        source.insert("after EntityTrackerEntry/updatePlayer(EntityPlayer)/collection", """

                                // CraftBukkit start - If sending own attributes send scaled health instead of current maximum health
                                if (this.tracker.getId() == entityplayer.getId()) {
                                    ((EntityPlayer) this.tracker).getBukkitEntity().injectScaledMaxHealth(collection, false);
                                }
                                // CraftBukkit end
        """);
        source.insert("before EntityTrackerEntry/updatePlayer(EntityPlayer)/if [15/16]", """
                            // CraftBukkit start - Fix for nonsensical head yaw
                            this.i = MathHelper.d(this.tracker.getHeadRotation() * 256.0F / 360.0F);
                            this.broadcast(new PacketPlayOutEntityHeadRotation(this.tracker, (byte) i));
                            // CraftBukkit end

        """);
        source.replace("head EntityTrackerEntry/c(EntityPlayer)", "after EntityTrackerEntry/c(EntityPlayer)/d1", """
                // CraftBukkit start - this.*Loc / 30 -> this.tracker.loc*
                double d0 = entityplayer.locX - this.tracker.locX;
                double d1 = entityplayer.locZ - this.tracker.locZ;
                // CraftBukkit end
        """);
        source.replace("EntityTrackerEntry/c()/call warn", """
                    // CraftBukkit start - Remove useless error spam, just return
                    // EntityTrackerEntry.p.warn("Fetching addPacket for removed entity");
                    return null;
                    // CraftBukkit end
        """);
        source.insert("head EntityTrackerEntry/clear(EntityPlayer)", """
                org.spigotmc.AsyncCatcher.catchOp( "player tracker clear"); // Spigot
        """);
    }
}
