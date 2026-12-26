package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NavigationAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NavigationAbstract/a", """
            protected final EntityInsentient a; public Entity getEntity() { return a; } // Paper - OBFHELPER
        """);
        source.replace("after NavigationAbstract/r", "after NavigationAbstract/s", """
            private Pathfinder s; public Pathfinder getPathfinder() { return this.s; } // Paper - OBFHELPER
        """);
        source.replace("head NavigationAbstract/a(double, double, double, int)", "after NavigationAbstract/a(double, double, double, int)/i", """
            public final PathEntity calculateDestination(double d0, double d1, double d2) { return a(d0, d1, d2, 0); } public final PathEntity a(double d0, double d1, double d2, int i) { // Paper - OBFHELPER
        """);
        source.replace("after NavigationAbstract/a(BlockPosition, int)/i", "tail NavigationAbstract/a(BlockPosition, int)", """
                // Paper start - add target parameter
                return this.a(blockposition, null, i);
            }
            @Nullable public PathEntity a(BlockPosition blockposition, Entity target, int i) {
                return this.a(ImmutableSet.of(blockposition), target, 8, false, i);
                // Paper end
        """);
        source.replace("head NavigationAbstract/a(Entity, int)", "tail NavigationAbstract/a(Entity, int)", """
            public final PathEntity calculateDestination(Entity entity) { return a(entity, 0); }  public PathEntity a(Entity entity, int i) {
                return this.a(ImmutableSet.of(new BlockPosition(entity)), entity, 16, true, i); // Paper
        """);
        source.insert("head NavigationAbstract/a(Set<BlockPosition>, int, boolean, int)", """
            // Paper start - Add target
        """);
        source.insert("after NavigationAbstract/a(Set<BlockPosition>, int, boolean, int)/i", """
                return this.a(set, null, i, flag, j);
            }
            @Nullable protected PathEntity a(Set<BlockPosition> set, Entity target, int i, boolean flag, int j) {
                // Paper end
        """);
        source.insert("before NavigationAbstract/a(Set<BlockPosition>, int, boolean, int)/call enter", """
                    // Paper start - Pathfind event
                    boolean copiedSet = false;
                    for (BlockPosition possibleTarget : set) {
                        if (!getEntity().getWorld().getWorldBorder().isInBounds(possibleTarget) || !new com.destroystokyo.paper.event.entity.EntityPathfindEvent(getEntity().getBukkitEntity(), // Paper - don't path out of world border
                            MCUtil.toLocation(getEntity().world, possibleTarget), target == null ? null : target.getBukkitEntity()).callEvent()) {
                            if (!copiedSet) {
                                copiedSet = true;
                                set = new java.util.HashSet<>(set);
                            }
                            // note: since we copy the set this remove call is safe, since we're iterating over the old copy
                            set.remove(possibleTarget);
                            if (set.isEmpty()) {
                                return null;
                            }
                        }
                    }
                    // Paper end
        """);
        source.insert("before NavigationAbstract/a(PathEntity, double)", """
            public boolean setDestination(@Nullable PathEntity pathentity, double speed) { return a(pathentity, speed); } // Paper - OBFHELPER
        """);
        source.replace("before NavigationAbstract/l()", "head NavigationAbstract/l()", """
            @Nullable public PathEntity getPathEntity() { return l(); } @Nullable // Paper - OBFHELPER
        """);
        source.insert("before NavigationAbstract/o()", """
            public void stopPathfinding() { o(); } // Paper - OBFHELPER
        """);
    }
}
