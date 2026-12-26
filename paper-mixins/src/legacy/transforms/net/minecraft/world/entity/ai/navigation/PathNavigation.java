package io.papermc.paper.transforms.net.minecraft.world.entity.ai.navigation;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathNavigation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PathNavigation/createPath(BlockPos, int)/block", "tail PathNavigation/createPath(BlockPos, int)", """
                // Paper start - EntityPathfindEvent
                return this.createPath(target, null, distance);
            }
            @Nullable
            public Path createPath(BlockPos target, @Nullable Entity entity, int distance) {
                return this.createPath(ImmutableSet.of(target), entity, 8, false, distance);
                // Paper end - EntityPathfindEvent
        """);
        source.replace("head PathNavigation/createPath(Entity, int)/block", "tail PathNavigation/createPath(Entity, int)", """
                return this.createPath(ImmutableSet.of(entity.blockPosition()), entity, 16, true, distance); // Paper - EntityPathfindEvent
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call isEmpty",
            //?} else {
            /*"after PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/range",
            *///?}
            """
                // Paper start - EntityPathfindEvent
                return this.createPath(positions, null, range, useHeadPos, distance, followRange);
            }

            @Nullable
            protected Path createPath(Set<BlockPos> positions, @Nullable Entity target, int range, boolean useHeadPos, int distance) {
                return this.createPath(positions, target, range, useHeadPos, distance, (float) this.mob.getAttributeValue(Attributes.FOLLOW_RANGE));
            }

            @Nullable protected Path createPath(Set<BlockPos> positions, @Nullable Entity target, int range, boolean useHeadPos, int distance, float followRange) {
                // Paper end - EntityPathfindEvent
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call get",
            //?} else {
            /*"before PathNavigation/createPath(Set<BlockPos>, int, boolean, int, float)/call push",
            *///?}
            """
                    // Paper start - EntityPathfindEvent
                    boolean copiedSet = false;
                    for (BlockPos possibleTarget : positions) {
                        if (!this.mob.getCommandSenderWorld().getWorldBorder().isWithinBounds(possibleTarget) || !new com.destroystokyo.paper.event.entity.EntityPathfindEvent(this.mob.getBukkitEntity(), // Paper - don't path out of world border
                            io.papermc.paper.util.MCUtil.toLocation(this.mob.level(), possibleTarget), target == null ? null : target.getBukkitEntity()).callEvent()) {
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
                    // Paper end - EntityPathfindEvent
        """);
        source.insert(
            //? if >= 1.20.6 {
            "before PathNavigation/moveTo(double, double, double, int, double)",
            //?} else {
            /*"before PathNavigation/moveTo(Entity, double)",
            *///?}
            """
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
        source.replace(
            //? if >= 1.21.3 {
            "before PathNavigation/moveTo(Entity, double)/return", "tail PathNavigation/moveTo(Entity, double)",
            //?} else {
            /*"after PathNavigation/moveTo(Entity, double)/path", "tail PathNavigation/moveTo(Entity, double)",
            *///?}
            """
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
