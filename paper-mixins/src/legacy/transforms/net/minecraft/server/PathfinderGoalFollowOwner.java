package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalFollowOwner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        // CraftBukkit start
        import org.bukkit.Location;
        import org.bukkit.craftbukkit.entity.CraftEntity;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.12.2 {
            "PathfinderGoalFollowOwner/e()/plus",
            //?} else {
            /*"after PathfinderGoalFollowOwner/e()/call r", "before PathfinderGoalFollowOwner/e()/call o",
            *///?}
            """
                                                // CraftBukkit start
                                                CraftEntity entity = this.d.getBukkitEntity();
                                                Location to = new Location(entity.getWorld(), (double) ((float) (i + l) + 0.5F), (double) k, (double) ((float) (j + i1) + 0.5F), this.d.yaw, this.d.pitch);
                                                EntityTeleportEvent event = new EntityTeleportEvent(entity, entity.getLocation(), to);
                                                this.d.world.getServer().getPluginManager().callEvent(event);
                                                if (event.isCancelled()) {
                                                    return;
                                                }
                                                to = event.getTo();

                                                this.d.setPositionRotation(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
                                                // CraftBukkit end
        """);
    }
}
