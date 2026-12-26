package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/map", """
                    // Paper start - Perf: remove streams and optimize collection
                    List<Map.Entry<Target, BlockPos>> map = Lists.newArrayList();
                    for (BlockPos pos : targetPositions) {
                        map.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("head PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)", "after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/node", """
            private Path findPath(Node node, List<Map.Entry<Target, BlockPos>> positions, float maxRange, int accuracy, float searchDepthMultiplier) { // Paper - optimize collection
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/set", """
                // Set<Target> set = targetPositions.keySet(); // Paper
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/use set [1/5]", """
                node.h = this.getBestH(node, positions); // Paper - optimize collection
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/set1", """
                // Set<Node> set1 = ImmutableSet.of(); // Paper - unused - diff on change
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/set2", """
                List<Map.Entry<Target, BlockPos>> entryList = Lists.newArrayListWithExpectedSize(positions.size()); // Paper - optimize collection
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/target", """
                    // Paper start - optimize collection
                    for (int positionIndex = 0, size = positions.size(); positionIndex < size; positionIndex++) {
                        final Map.Entry<Target, BlockPos> entry = positions.get(positionIndex);
                        Target target = entry.getKey();
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/call add", """
                            entryList.add(entry);
                            // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("before PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/if [3/6]", "after PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/use set2 [2/4]", """
                    if (!entryList.isEmpty()) { // Paper - Perf: remove streams and optimize collection; rename
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/use set [4/5]", """
                                node2.h = this.getBestH(node2, positions) * 1.5F; // Paper - Perf: remove streams and optimize collection
        """);
        source.replace("PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/optional", """
                // Paper start - Perf: remove streams and optimize collection
                Path best = null;
                boolean entryListIsEmpty = entryList.isEmpty();
                Comparator<Path> comparator = entryListIsEmpty
                    ? Comparator.comparingInt(Path::getNodeCount)
                    : Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount);
                for (Map.Entry<Target, BlockPos> entry : entryListIsEmpty ? positions : entryList) {
                    Path path = this.reconstructPath(entry.getKey().getBestNode(), entry.getValue(), !entryListIsEmpty);
                    if (best == null || comparator.compare(path, best) < 0) {
                        best = path;
                    }
                }
        """);
        source.replace("before PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)/return", "tail PathFinder/findPath(Node, Map<Target, BlockPos>, float, int, float)", """
                return best;
                // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("before PathFinder/getBestH(Node, Set<Target>)", "after PathFinder/getBestH(Node, Set<Target>)/node", """
            private float getBestH(Node node, List<Map.Entry<Target, BlockPos>> targets) { // Paper - Perf: remove streams and optimize collection; Set<Target> -> List<Map.Entry<Target, BlockPos>>
        """);
        source.replace("PathFinder/getBestH(Node, Set<Target>)/target", """
                // Paper start - Perf: remove streams and optimize collection
                for (int i = 0, targetsSize = targets.size(); i < targetsSize; i++) {
                    final Target target = targets.get(i).getKey();
                    // Paper end - Perf: remove streams and optimize collection
        """);
    }
}
