package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalFollowOwner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access PathfinderNormal", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        source.replace("PathfinderGoalFollowOwner/a(int, int, int)/plus", """
                    // CraftBukkit start
                    CraftEntity entity = this.a.getBukkitEntity();
                    Location to = new Location(entity.getWorld(), (double) i + 0.5D, (double) j, (double) k + 0.5D, this.a.yaw, this.a.pitch);
                    EntityTeleportEvent event = new EntityTeleportEvent(entity, entity.getLocation(), to);
                    this.a.world.getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return false;
                    }
                    to = event.getTo();

                    this.a.setPositionRotation(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
                    // CraftBukkit end
        """);
    }
}
