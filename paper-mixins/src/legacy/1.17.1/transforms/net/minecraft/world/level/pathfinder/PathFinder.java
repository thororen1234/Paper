package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.19.4 {
        source.replace("PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/map", """
                    // Paper start - remove streams - and optimize collection
                    List<Map.Entry<Target, BlockPos>> map = Lists.newArrayList();
                    for (BlockPos pos : positions) {
                        map.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getGoal(pos.getX(), pos.getY(), pos.getZ()), pos));
                    }
                    // Paper end
        """);
        //?} else {
        /*source.replace("after PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/node", "after PathFinder/findPath(PathNavigationRegion, Mob, Set<BlockPos>, float, int, float)/map", """
                // Paper start - remove streams - and optimize collection
                List<Map.Entry<Target, BlockPos>> map = Lists.newArrayList();
                for (BlockPos blockPos : positions) {
                    map.add(new java.util.AbstractMap.SimpleEntry<>(this.nodeEvaluator.getGoal(blockPos.getX(), blockPos.getY(), blockPos.getZ()), blockPos));
                }
                // Paper end
        """);
        *///?}
        source.replace("head PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)", "after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/profiler", """
            // Paper start - optimize collection
            private Path findPath(ProfilerFiller profiler, Node startNode, List<Map.Entry<Target, BlockPos>> positions, float followRange, int distance, float rangeMultiplier) {
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/set",
        //? if >= 1.19.4 {
            """
                // Set<Target> set = positions.keySet();
        """);
        //?} else {
        /*    """
                //Set<Target> set = positions.keySet();
        """);
        *///?}
        source.replace("after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/assignment [1/9]", "after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/assignment [2/9]", """
                startNode.h = this.getBestH(startNode, positions); // Paper - optimize collection
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/set2", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/i",
        //? if >= 1.19.4 {
            """
                // Set<Node> set2 = ImmutableSet.of(); // Paper - unused - diff on change
        """);
        //?} else {
        /*    """
                //Set<Node> set2 = ImmutableSet.of(); // Paper - unused - diff on change
        """);
        *///?}
        source.replace("after PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/i", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/j", """
                List<Map.Entry<Target, BlockPos>> entryList = Lists.newArrayListWithExpectedSize(positions.size()); // Paper - optimize collection
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/enhanced_for_loop", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/less_than_equal", """
                    // Paper start - optimize collection
                    for(int i1 = 0; i1 < positions.size(); i1++) {
                        final Map.Entry<Target, BlockPos> entry = positions.get(i1);
                        Target target = entry.getKey();
        """);
        source.replace("PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/call add", """
                            entryList.add(entry);
                            // Paper end
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/if [3/6]", "head PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/block [6/13]", """
                    if (!entryList.isEmpty()) { // Paper - rename variable
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/multiply [2/2]", "before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/if [6/6]", """
                                node2.h = this.getBestH(node2, positions) * 1.5F; // Paper - list instead of set
        """);
        source.replace("before PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)/optional", "tail PathFinder/findPath(ProfilerFiller, Node, Map<Target, BlockPos>, float, int, float)", """
                // Paper start - remove streams - and optimize collection
                Path best = null;
                boolean entryListIsEmpty = entryList.isEmpty();
                Comparator<Path> comparator = entryListIsEmpty ? Comparator.comparingInt(Path::getNodeCount)
                    : Comparator.comparingDouble(Path::getDistToTarget).thenComparingInt(Path::getNodeCount);
                for (Map.Entry<Target, BlockPos> entry : entryListIsEmpty ? positions : entryList) {
                    Path path = this.reconstructPath(entry.getKey().getBestNode(), entry.getValue(), !entryListIsEmpty);
                    if (best == null || comparator.compare(path, best) < 0)
                        best = path;
                }
                return best;
                // Paper end
        """);
        source.replace("before PathFinder/getBestH(Node, Set<Target>)", "head PathFinder/getBestH(Node, Set<Target>)", """
            private float getBestH(Node node, List<Map.Entry<Target, BlockPos>> targets) { // Paper - optimize collection - Set<Target> -> List<Map.Entry<Target, BlockPos>>
        """);
        source.replace("before PathFinder/getBestH(Node, Set<Target>)/target", "before PathFinder/getBestH(Node, Set<Target>)/g", """
                // Paper start - optimize collection
                for (int i = 0, targetsSize = targets.size(); i < targetsSize; i++) {
                    final Target target = targets.get(i).getKey();
                    // Paper end
        """);
    }
}
