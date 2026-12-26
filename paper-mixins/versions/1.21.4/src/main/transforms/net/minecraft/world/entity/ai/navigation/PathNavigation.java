package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathNavigation/createPath(BlockPos, int)/block", "tail PathNavigation/createPath(BlockPos, int)", """
                // Paper start - EntityPathfindEvent
                return this.createPath(pos, null, accuracy);
            }
            @Nullable
            public Path createPath(BlockPos target, @Nullable Entity entity, int accuracy) {
                return this.createPath(ImmutableSet.of(target), entity, 8, false, accuracy);
                // Paper end - EntityPathfindEvent
        """);
        source.replace("head PathNavigation/createPath(Entity, int)/block", "tail PathNavigation/createPath(Entity, int)", """
                return this.createPath(ImmutableSet.of(entity.blockPosition()), entity, 16, true, accuracy); // Paper - EntityPathfindEvent
        """);
        source.insert("before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call isEmpty", """
                // Paper start - EntityPathfindEvent
                return this.createPath(targets, null, regionOffset, offsetUpward, accuracy, followRange);
            }

            @Nullable
            protected Path createPath(Set<BlockPos> targets, @Nullable Entity target, int regionOffset, boolean offsetUpward, int accuracy) {
                return this.createPath(targets, target, regionOffset, offsetUpward, accuracy, (float) this.mob.getAttributeValue(Attributes.FOLLOW_RANGE));
            }

            @Nullable
            protected Path createPath(Set<BlockPos> targets, @Nullable Entity target, int regionOffset, boolean offsetUpward, int accuracy, float followRange) {
                // Paper end - EntityPathfindEvent
        """);
        source.insert("before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call get", """
                    // Paper start - EntityPathfindEvent
                    boolean copiedSet = false;
                    for (BlockPos possibleTarget : targets) {
                        if (!this.mob.level().getWorldBorder().isWithinBounds(possibleTarget) || !new com.destroystokyo.paper.event.entity.EntityPathfindEvent(this.mob.getBukkitEntity(), // Paper - don't path out of world border
                            io.papermc.paper.util.MCUtil.toLocation(this.mob.level(), possibleTarget), target == null ? null : target.getBukkitEntity()).callEvent()) {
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
        source.insert("head PathNavigation/moveTo(Entity, double)", """
                // Paper start - Perf: Optimise pathfinding
                if (this.pathfindFailures > 10 && this.path == null && net.minecraft.server.MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }
                // Paper end - Perf: Optimise pathfinding
        """);
        source.replace("before PathNavigation/moveTo(Entity, double)/return", "tail PathNavigation/moveTo(Entity, double)", """
                // Paper start - Perf: Optimise pathfinding
                if (path != null && this.moveTo(path, speed)) {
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
