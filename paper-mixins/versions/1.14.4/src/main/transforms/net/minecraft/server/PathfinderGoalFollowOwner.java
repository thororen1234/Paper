package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalFollowOwner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use java", """
        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalFollowOwner/e()/less_than", "before PathfinderGoalFollowOwner/e()/call o", """
                                                // CraftBukkit start
                                                CraftEntity entity = this.a.getBukkitEntity();
                                                Location to = new Location(entity.getWorld(), (double) ((float) (i + l) + 0.5F), (double) k, (double) ((float) (j + i1) + 0.5F), this.a.yaw, this.a.pitch);
                                                EntityTeleportEvent event = new EntityTeleportEvent(entity, entity.getLocation(), to);
                                                this.a.world.getServer().getPluginManager().callEvent(event);
                                                if (event.isCancelled()) {
                                                    return;
                                                }
                                                to = event.getTo();

                                                this.a.setPositionRotation(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
                                                // CraftBukkit end
        """);
    }
}
