package io.papermc.paper.structural.shared;

import io.papermc.paper.structural.Source;

public final class EntityTrackerEntryEdits {

    private EntityTrackerEntryEdits() {
    }

    public static void fireVelocityEvent(final Source source, final String node) {
        source.replace(node, """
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
    }
}
