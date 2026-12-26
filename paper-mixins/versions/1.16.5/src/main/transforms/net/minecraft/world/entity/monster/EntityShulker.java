package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityShulker implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityShulker", """
        // CraftBukkit start
        import net.minecraft.server.level.WorldServer;
        import org.bukkit.Location;
        import org.bukkit.event.entity.EntityTeleportEvent;
        // CraftBukkit end

        """);
        source.replace("after EntityShulker/bq", "after EntityShulker/access n", """
            public static final DataWatcherObject<EnumDirection> b = DataWatcher.a(EntityShulker.class, DataWatcherRegistry.n); // PAIL protected -> public, rename ATTACH_FACE
        """);
        source.replace("EntityShulker/initPathfinder()/new_array", """
                this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[0])).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.insert("after EntityShulker/eK()/not_equal_to", """
                                // CraftBukkit start
                                EntityTeleportEvent teleport = new EntityTeleportEvent(this.getBukkitEntity(), this.getBukkitEntity().getLocation(), new Location(this.world.getWorld(), blockposition1.getX(), blockposition1.getY(), blockposition1.getZ()));
                                this.world.getServer().getPluginManager().callEvent(teleport);
                                if (!teleport.isCancelled()) {
                                    Location to = teleport.getTo();
                                    blockposition1 = new BlockPosition(to.getX(), to.getY(), to.getZ());
                                } else {
                                    return false;
                                }
                                // CraftBukkit end
        """);
        source.insert("after EntityShulker/a(DataWatcherObject<?>)/plus", """
                        if (valid) ((WorldServer) world).chunkCheck(this); // CraftBukkit
        """);
    }
}
