package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathNavigation/createPath(BlockPos, int)/call of", """
                // Paper start - EntityPathfindEvent
                return this.createPath(pos, null, reachRange);
            }
            public @Nullable Path createPath(BlockPos pos, @Nullable Entity entity, int reachRange) {
                return this.createPath(ImmutableSet.of(pos), entity, 8, false, reachRange);
                // Paper end - EntityPathfindEvent
        """);
        source.replace("PathNavigation/createPath(Entity, int)/call of", """
                return this.createPath(ImmutableSet.of(target.blockPosition()), target, 16, true, reachRange); // Paper - EntityPathfindEvent
        """);
        source.insert("before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call isEmpty", """
                // Paper start - EntityPathfindEvent
                return this.createPath(targets, null, radiusOffset, above, reachRange, maxPathLength);
            }

            protected @Nullable Path createPath(Set<BlockPos> targets, @Nullable Entity target, int radiusOffset, boolean above, int reachRange) {
                return this.createPath(targets, target, radiusOffset, above, reachRange, this.getMaxPathLength());
            }

            protected @Nullable Path createPath(Set<BlockPos> targets, @Nullable Entity target, int radiusOffset, boolean above, int reachRange, float maxPathLength) {
                // Paper end - EntityPathfindEvent
        """);
        source.insert("before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call get", """
                // Paper start - EntityPathfindEvent
                boolean copiedSet = false;
                for (BlockPos possibleTarget : targets) {
                    if (!this.mob.level().getWorldBorder().isWithinBounds(possibleTarget) || !new com.destroystokyo.paper.event.entity.EntityPathfindEvent(this.mob.getBukkitEntity(), // Paper - don't path out of world border
                        org.bukkit.craftbukkit.util.CraftLocation.toBukkit(possibleTarget, this.mob.level()), target == null ? null : target.getBukkitEntity()).callEvent()) {
                        if (!copiedSet) {
                            copiedSet = true;
                            targets = new java.util.HashSet<>(targets);
                        }
                        // note: since we copy the set this remove call is safe, since we're iterating over the old copy
                        targets.remove(possibleTarget);
                        if (targets.isEmpty()) {
                            return null;
                        }
                    }
                }
                // Paper end - EntityPathfindEvent
        """);
        source.insert("before PathNavigation/moveTo(double, double, double, double)", """
            // Paper start - Perf: Optimise pathfinding
            private int lastFailure = 0;
            private int pathfindFailures = 0;
            // Paper end - Perf: Optimise pathfinding

        """);
        source.insert("before PathNavigation/moveTo(Entity, int, double)/call createPath", """
                // Paper start - Perf: Optimise pathfinding
                if (this.pathfindFailures > 10 && this.path == null && net.minecraft.server.MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }
                // Paper end - Perf: Optimise pathfinding
        """);
        source.replace("PathNavigation/moveTo(Entity, int, double)/call moveTo", """
                // Paper start - Perf: Optimise pathfinding
                if (newPath != null && this.moveTo(newPath, speedModifier)) {
                    this.lastFailure = 0;
                    this.pathfindFailures = 0;
                    return true;
                } else {
                    this.pathfindFailures++;
                    this.lastFailure = net.minecraft.server.MinecraftServer.currentTick;
                    return false;
                }
                // Paper end - Perf: Optimise pathfinding
        """);
    }
}
