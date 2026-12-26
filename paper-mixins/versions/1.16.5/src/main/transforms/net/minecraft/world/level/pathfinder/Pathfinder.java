package io.papermc.paper.transforms.net.minecraft.world.level.pathfinder;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pathfinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Pathfinder/b", "after Pathfinder/c", """
            private final PathfinderAbstract c; public PathfinderAbstract getPathfinder() { return this.c; }  // Paper - OBFHELPER
        """);
        source.replace("Pathfinder/a(ChunkCache, EntityInsentient, Set<BlockPosition>, float, int, float)/map", """
                // Paper start - remove streams - and optimize collection
                List<Map.Entry<PathDestination, BlockPosition>> map = Lists.newArrayList();
                for (BlockPosition blockposition : set) {
                    map.add(new java.util.AbstractMap.SimpleEntry<>(this.c.a((double) blockposition.getX(), blockposition.getY(), blockposition.getZ()), blockposition));
                }
                // Paper end
        """);
        source.replace("head Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/set", """
            private PathEntity a(PathPoint pathpoint, List<Map.Entry<PathDestination, BlockPosition>> list, float f, int i, float f1) { // Paper - optimize collection
                //Set<PathDestination> set = map.keySet(); // Paper
        """);
        source.replace("Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call a [1/11]", """
                pathpoint.f = this.a(pathpoint, list); // Paper - optimize collection
        """);
        source.replace("after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/j", "before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/k", """
                List<Map.Entry<PathDestination, BlockPosition>> set2 = Lists.newArrayListWithExpectedSize(list.size()); // Paper - optimize collection
        """);
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/iterator", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call next", """
                    // Paper start - optimize collection
                    for (int i1 = 0; i1 < list.size(); i1++) {
                        Map.Entry<PathDestination, BlockPosition> entry = list.get(i1);
                        PathDestination pathdestination = entry.getKey();
        """);
        source.replace("Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call add", """
                            set2.add(entry);
                            // Paper end
        """);
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call a [7/11]", "before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/if [6/7]", """
                                pathpoint2.f = this.a(pathpoint2, list) * 1.5F; // Paper - list instead of set
        """);
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/optional", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/use pathentity", """
                // Paper start - remove streams - and optimize collection
                PathEntity best = null;
                boolean useSet1 = set2.isEmpty();
                Comparator<PathEntity> comparator = useSet1 ? Comparator.comparingInt(PathEntity::e)
                    : Comparator.comparingDouble(PathEntity::n).thenComparingInt(PathEntity::e);
                for (Map.Entry<PathDestination, BlockPosition> entry : useSet1 ? list : set2) {
                    PathEntity pathEntity = this.a(entry.getKey().d(), entry.getValue(), !useSet1);
                    if (best == null || comparator.compare(pathEntity, best) < 0)
                        best = pathEntity;
        """);
        source.insert("tail Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)", """
                return best;
                // Paper end
        """);
        source.replace("before Pathfinder/a(PathPoint, Set<PathDestination>)", "head Pathfinder/a(PathPoint, Set<PathDestination>)", """
            private float a(PathPoint pathpoint, List<Map.Entry<PathDestination, BlockPosition>> list) { // Paper - optimize collection
        """);
        source.replace("before Pathfinder/a(PathPoint, Set<PathDestination>)/for_loop", "after Pathfinder/a(PathPoint, Set<PathDestination>)/type_cast", """
                // Paper start - optimize collection
                for (int i = 0, listSize = list.size(); i < listSize; f = Math.min(f1, f), i++) { // Paper
                    PathDestination pathdestination = list.get(i).getKey(); // Paper
                    // Paper end
        """);
    }
}
