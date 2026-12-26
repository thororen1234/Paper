package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NavigationAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NavigationAbstract/a", """
            protected EntityInsentient a; public Entity getEntity() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after NavigationAbstract/q", "after NavigationAbstract/r", """
            private Pathfinder r; public Pathfinder getPathfinder() { return r; } // Paper - OBFHELPER
        """);
        source.insert("before NavigationAbstract/<init>(EntityInsentient, World)", """
            private void setWorld() { if (getPathfinder() != null && getPathfinder().getPathfinder() != null) getPathfinder().getPathfinder().world = getEntity().world; } // Paper
        """);
        source.insert("tail NavigationAbstract/<init>(EntityInsentient, World)", """
                setWorld(); // Paper
        """);
        source.replace("head NavigationAbstract/a(double, double, double)", "after NavigationAbstract/a(double, double, double)/d0", """
            public final PathEntity calculateDestination(double d0, double d1, double d2) { return a(d0, d1, d2); } @Nullable public final PathEntity a(double d0, double d1, double d2) { // Paper - OBFHELPER
        """);
        source.insert("after NavigationAbstract/b(BlockPosition)/modifiers", """
                if (!getEntity().getWorld().getWorldBorder().isInBounds(blockposition)) return null; // Paper - don't path out of world border
        """);
        source.insert("before NavigationAbstract/b(BlockPosition)/assignment", """
                    if (!new com.destroystokyo.paper.event.entity.EntityPathfindEvent(getEntity().getBukkitEntity(), MCUtil.toLocation(getEntity().world, blockposition), null).callEvent()) { return null; } // Paper
        """);
        source.replace("head NavigationAbstract/a(Entity)", "after NavigationAbstract/a(Entity)/entity", """
            public PathEntity calculateDestination(Entity entity) { return a(entity); } @Nullable public PathEntity a(Entity entity) { // Paper - OBFHELPER
        """);
        source.replace("after NavigationAbstract/a(Entity)/blockposition", "before NavigationAbstract/a(Entity)/call equals", """
                    if (!getEntity().getWorld().getWorldBorder().isInBounds(blockposition)) return null; // Paper - don't path out of world border
        """);
        source.insert("before NavigationAbstract/a(Entity)/assignment", """
                        if (!new com.destroystokyo.paper.event.entity.EntityPathfindEvent(getEntity().getBukkitEntity(), MCUtil.toLocation(entity.world, blockposition), entity.getBukkitEntity()).callEvent()) { return null; } // Paper
        """);
        source.insert("head NavigationAbstract/a(Entity, double)", """
                // Paper start - Pathfinding optimizations
                if (this.pathfindFailures > 10 && this.c == null && MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }

        """);
        source.replace("before NavigationAbstract/a(Entity, double)/return", "tail NavigationAbstract/a(Entity, double)", """
                if (pathentity != null && this.a(pathentity, d0)) {
                    this.lastFailure = 0;
                    this.pathfindFailures = 0;
                    return true;
                } else {
                    this.pathfindFailures++;
                    this.lastFailure = MinecraftServer.currentTick;
                    return false;
                }
        """);
        source.insert("after NavigationAbstract/a(Entity, double)", """
            private int lastFailure = 0;
            private int pathfindFailures = 0;
            // Paper end
        """);
        source.insert("before NavigationAbstract/a(PathEntity, double)", """
            public boolean setDestination(@Nullable PathEntity pathentity, double speed) { return a(pathentity, speed); } // Paper - OBFHELPER
        """);
        source.replace("after NavigationAbstract/a(PathEntity, double)", "head NavigationAbstract/m()", """
            @Nullable public PathEntity getPathEntity() { return m(); } @Nullable // Paper - OBFHELPER
        """);
        source.insert("head NavigationAbstract/d()", """
                setWorld(); // Paper
        """);
        source.insert("before NavigationAbstract/q()", """
            public void stopPathfinding() { q(); } // Paper - OBFHELPER
        """);
        source.insert("head NavigationAbstract/q()", """
                this.pathfindFailures = 0; this.lastFailure = 0; // Paper - Pathfinding optimizations
        """);
    }
}
