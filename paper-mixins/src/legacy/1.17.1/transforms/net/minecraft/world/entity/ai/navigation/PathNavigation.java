package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access tags", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("PathNavigation/mob", """
            protected final Mob mob; public final Mob getEntity() { return this.mob; } // Paper - public accessor
        """);
        source.replace("after PathNavigation/maxDistanceToWaypoint", "before PathNavigation/timeLastRecompute", """
            protected boolean hasDelayedRecomputation; protected final boolean needsPathRecalculation() { return this.hasDelayedRecomputation; } // Paper - public accessor
        """);
        source.insert("after PathNavigation/isStuck", """

            // Paper start
            public boolean isViableForPathRecalculationChecking() {
                return !this.needsPathRecalculation() &&
                        (this.path != null && !this.path.isDone() && this.path.getNodeCount() != 0);
            }
            // Paper end
        """);
        source.replace("head PathNavigation/createPath(BlockPos, int)/block", "tail PathNavigation/createPath(BlockPos, int)", """
                // Paper start - add target entity parameter
                return this.createPath(target, null, distance);
            }
            @Nullable
            public Path createPath(BlockPos target, Entity entity, int distance) {
                return this.createPath(ImmutableSet.of(target), entity, 8, false, distance);
                // Paper end
        """);
        source.replace("head PathNavigation/createPath(Entity, int)/block", "tail PathNavigation/createPath(Entity, int)", """
                return this.createPath(ImmutableSet.of(entity.blockPosition()), entity, 16, true, distance); // Paper
        """);
        source.insert("after PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/range", """
                return this.createPath(positions, null, range, useHeadPos, distance, (float) this.mob.getAttributeValue(Attributes.FOLLOW_RANGE));
            }

            @Nullable
            protected Path createPath(Set<BlockPos> positions, Entity target, int range, boolean useHeadPos, int distance) {
                return this.createPath(positions, target, range, useHeadPos, distance, (float) this.mob.getAttributeValue(Attributes.FOLLOW_RANGE));
            }

            @Nullable protected Path createPath(Set<BlockPos> positions, Entity target, int range, boolean useHeadPos, int distance, float followRange) {
                // Paper end
        """);
        source.insert("before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call push", """
                    // Paper start - Pathfind event
                    boolean copiedSet = false;
                    for (BlockPos possibleTarget : positions) {
                        if (!this.mob.getCommandSenderWorld().getWorldBorder().isWithinBounds(possibleTarget) || !new com.destroystokyo.paper.event.entity.EntityPathfindEvent(this.mob.getBukkitEntity(), // Paper - don't path out of world border
                            MCUtil.toLocation(this.mob.level, possibleTarget), target == null ? null : target.getBukkitEntity()).callEvent()) {
                            if (!copiedSet) {
                                copiedSet = true;
                                positions = new java.util.HashSet<>(positions);
                            }
                            // note: since we copy the set this remove call is safe, since we're iterating over the old copy
                            positions.remove(possibleTarget);
                            if (positions.isEmpty()) {
                                return null;
                            }
                        }
                    }
                    // Paper end
        """);
        source.insert("before PathNavigation/moveTo(Entity, double)", """
            // Paper start - optimise pathfinding
            private int lastFailure = 0;
            private int pathfindFailures = 0;
            // Paper end

        """);
        source.insert("head PathNavigation/moveTo(Entity, double)", """
                // Paper start - Pathfinding optimizations
                if (this.pathfindFailures > 10 && this.path == null && net.minecraft.server.MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }
                // Paper end
        """);
        source.replace("after PathNavigation/moveTo(Entity, double)/path", "tail PathNavigation/moveTo(Entity, double)", """
                // Paper start - Pathfinding optimizations
                if (path != null && this.moveTo(path, speed)) {
                    this.lastFailure = 0;
                    this.pathfindFailures = 0;
                    return true;
                } else {
                    this.pathfindFailures++;
                    this.lastFailure = net.minecraft.server.MinecraftServer.currentTick;
                    return false;
                }
                // Paper end
        """);
        //? if >= 1.18.2 {
        source.replace("before PathNavigation/shouldRecomputePath(BlockPos)/call isDone", "before PathNavigation/shouldRecomputePath(BlockPos)/node", """
                } else if (this.path != null && !this.path.isDone() && this.path.getNodeCount() != 0) { // Paper - diff on change - needed for isViableForPathRecalculationChecking()
        """);
        //?} else {
        /*source.replace("head PathNavigation/recomputePath(BlockPos)", "before PathNavigation/recomputePath(BlockPos)/node", """
                if (this.path != null && !this.path.isDone() && this.path.getNodeCount() != 0) { // Paper - diff on change - needed for isViableForPathRecalculationChecking()
        """);
        *///?}
    }
}
