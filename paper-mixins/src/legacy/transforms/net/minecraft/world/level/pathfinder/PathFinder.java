package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/map",
        //? if >= 1.20.6 {
            """
                    // Paper start - Perf: remove streams and optimize collection
                    List<Map.Entry<Target, BlockPos>> map = Lists.newArrayList();
                    for (final BlockPos pos : positions) {
                        map.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getTarget(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end - Perf: remove streams and optimize collection
        """);
        //?} else {
        /*    """
                    // Paper start - Perf: remove streams and optimize collection
                    List<Map.Entry<Target, BlockPos>> map = Lists.newArrayList();
                    for (BlockPos pos : positions) {
                        map.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getGoal(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end - Perf: remove streams and optimize collection
        """);
        *///?}
        source.replace("head PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)", "after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/profiler", """
            // Paper start - Perf: remove streams and optimize collection
            private Path findPath(ProfilerFiller profiler, Node startNode, List<Map.Entry<Target, BlockPos>> positions, float followRange, int distance, float rangeMultiplier) {
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/set", """
                // Set<Target> set = positions.keySet();
        """);
        source.replace("after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/assignment [1/9]", "after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/assignment [2/9]", """
                startNode.h = this.getBestH(startNode, positions); // Paper - optimize collection
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/set2", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/i", """
                // Set<Node> set2 = ImmutableSet.of(); // Paper - unused - diff on change
        """);
        source.replace("after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/i", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/j", """
                List<Map.Entry<Target, BlockPos>> entryList = Lists.newArrayListWithExpectedSize(positions.size()); // Paper - optimize collection
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/target", """
                    // Paper start - optimize collection
                    for (int i1 = 0; i1 < positions.size(); i1++) {
                        final Map.Entry<Target, BlockPos> entry = positions.get(i1);
                        Target target = entry.getKey();
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/call add", """
                            entryList.add(entry);
                            // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/if [3/6]", "head PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/block [6/11]", """
                    if (!entryList.isEmpty()) { // Paper - Perf: remove streams and optimize collection; rename
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/multiply [2/2]", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/if [6/6]", """
                                node2.h = this.getBestH(node2, positions) * 1.5F; // Paper - Perf: remove streams and optimize collection
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/optional", """
                // Paper start - Perf: remove streams and optimize collection
                Path best = null;
                boolean entryListIsEmpty = entryList.isEmpty();
                Comparator<Path> comparator = entryListIsEmpty ? Comparator.comparingInt(Path::getNodeCount)
                    : Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount);
                for (Map.Entry<Target, BlockPos> entry : entryListIsEmpty ? positions : entryList) {
                    Path path = this.reconstructPath(entry.getKey().getBestNode(), entry.getValue(), !entryListIsEmpty);
                    if (best == null || comparator.compare(path, best) < 0)
                        best = path;
                }
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/return", "tail PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)", """
                return best;
                // Paper end - Perf: remove streams and optimize collection
        """);
        source.replace("before PathFinder/getBestH(Node, Set<Target>)", "head PathFinder/getBestH(Node, Set<Target>)", """
            private float getBestH(Node node, List<Map.Entry<Target, BlockPos>> targets) { // Paper - Perf: remove streams and optimize collection; Set<Target> -> List<Map.Entry<Target, BlockPos>>
        """);
        source.replace("before PathFinder/getBestH(Node, Set<Target>)/target", "before PathFinder/getBestH(Node, Set<Target>)/g", """
                // Paper start - Perf: remove streams and optimize collection
                for (int i = 0, targetsSize = targets.size(); i < targetsSize; i++) {
                    final Target target = targets.get(i).getKey();
                    // Paper end - Perf: remove streams and optimize collection
        """);
    }
}
