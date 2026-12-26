package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/call collect", """
                    // Paper start - Perf: remove streams and optimize collection
                    List<Map.Entry<Target, BlockPos>> tos = Lists.newArrayList();
                    for (BlockPos pos : targets) {
                        tos.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end - Perf: remove streams and optimize collection
            """);
        } else {
            source.replace("PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/call collect", """
                    // Paper start - Perf: remove streams and optimize collection
                    List<Map.Entry<Target, BlockPos>> tos = new java.util.ArrayList<>();
                    for (BlockPos pos : targets) {
                        tos.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end - Perf: remove streams and optimize collection
            """);
        }
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/from", """
                final Node from, final List<Map.Entry<Target, BlockPos>> targets, final float maxPathLength, final int reachRange, final float maxVisitedNodesMultiplier // Paper - optimize collection
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call keySet", """
                //Set<Target> targets = targetMap.keySet(); // Paper - unused
        """);
        if (source.version().equals("26.3")) {
            source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call size", """
                    List<Map.Entry<Target, BlockPos>> reachedTargets = Lists.newArrayListWithExpectedSize(targets.size()); // Paper - optimize collection
            """);
        } else {
            source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call size", """
                    List<Map.Entry<Target, BlockPos>> reachedTargets = new java.util.ArrayList<>(targets.size()); // Paper - optimize collection
            """);
        }
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/target [1/3]", """
                    // Paper start - Perf: remove streams and optimize collection
                    for (int positionIndex = 0, size = targets.size(); positionIndex < size; positionIndex++) {
                        final Map.Entry<Target, BlockPos> entry = targets.get(positionIndex);
                        Target target = entry.getKey();
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call add [1/2]", """
                            reachedTargets.add(entry);
                            // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("before PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/optPath", "after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/null_literal", """
                // Paper start - Perf: remove streams and optimize collection
                Path best = null;
                boolean entryListIsEmpty = reachedTargets.isEmpty();
                Comparator<Path> comparator = entryListIsEmpty
                    ? Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount)
                    : Comparator.comparingInt(Path::getNodeCount);
                for (Map.Entry<Target, BlockPos> entry : entryListIsEmpty ? targets : reachedTargets) {
                    Path path = this.reconstructPath(entry.getKey().getBestNode(), entry.getValue(), !entryListIsEmpty);
                    if (best == null || comparator.compare(path, best) < 0) {
                        best = path;
                    }
        """);
        if (source.version().equals("26.3")) {
            source.replace("after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/if [8/9]", "after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call copyOf", """
                    profiler.pop();
                    if (captureDebug && best != null) {
                        Set<Target> set = Sets.newHashSet();
                        for(Map.Entry<Target, BlockPos> entry : targets) {
                            set.add(entry.getKey());
                        }
                        best.setDebug(List.of(this.openSet.getHeap()), List.copyOf(closedSet), set);
            """);
        } else {
            source.replace("after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/if [8/9]", "after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call copyOf", """
                    profiler.pop();
                    if (captureDebug && best != null) {
                        Set<Target> set = new HashSet<>();
                        for(Map.Entry<Target, BlockPos> entry : targets) {
                            set.add(entry.getKey());
                        }
                        best.setDebug(List.of(this.openSet.getHeap()), List.copyOf(closedSet), set);
            """);
        }
        source.replace("after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/if [9/9]", "tail PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)", """
                return best;
                // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("PathFinder/getBestH(Node, Set<Target>)/from", """
            private float getBestH(final Node from, final List<Map.Entry<Target, BlockPos>> targets) { // Paper - Perf: remove streams and optimize collection; Set<Target> -> List<Map.Entry<Target, BlockPos>>
        """);
        source.replace("PathFinder/getBestH(Node, Set<Target>)/target", """
                // Paper start - Perf: remove streams and optimize collection
                for (int i = 0, targetsSize = targets.size(); i < targetsSize; i++) {
                    final Target target = targets.get(i).getKey();
                    // Paper end - Perf: remove streams and optimize collection
        """);
    }
}
