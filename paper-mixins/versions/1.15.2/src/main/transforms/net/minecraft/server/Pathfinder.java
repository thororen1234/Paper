package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pathfinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Pathfinder/d", "after Pathfinder/e", """
            private final PathfinderAbstract e; public PathfinderAbstract getPathfinder() { return this.e; }  // Paper - OBFHELPER
        """);
        source.replace("Pathfinder/a(ChunkCache, EntityInsentient, Set<BlockPosition>, float, int, float)/map", """
                // Paper start - remove streams - and optimize collection
                List<Map.Entry<PathDestination, BlockPosition>> map = new java.util.ArrayList<>();
                for (BlockPosition blockposition : set) {
                    // cast is important
                    //noinspection RedundantCast
                    PathDestination path = this.e.a((double) blockposition.getX(), (double) blockposition.getY(), (double) blockposition.getZ());
                    map.add(new java.util.AbstractMap.SimpleEntry<>(path, blockposition));
                }
                // Paper end
        """);
        source.replace("head Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/set", """
            private PathEntity a(PathPoint pathpoint, java.util.List<java.util.Map.Entry<PathDestination, BlockPosition>> list, float f, int i, float f1) { // Paper - list instead of set
                //Set<PathDestination> set = map.keySet(); // Paper
        """);
        source.replace("Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call a [1/11]", """
                pathpoint.f = this.a(pathpoint, list); // Paper - list instead of map
        """);
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call forEach", "head Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/block [5/16]", """
                    // Paper start - remove streams
                    for (int i1 = 0, listSize = list.size(); i1 < listSize; i1++) {
                        PathDestination pathdestination = list.get(i1).getKey();
                        if (pathpoint1.c(pathdestination) <= (float) i) {
                            pathdestination.e();
                        }
                    }
                    boolean result = false;
                    for (int i1 = 0, listSize = list.size(); i1 < listSize; i1++) {
                        PathDestination pathdestination = list.get(i1).getKey();
                        if (pathdestination.f()) {
                            result = true;
                            break;
                        }
                    }
                    if (result) {
                        // Paper end
        """);
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call a [7/11]", "before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/if [5/7]", """
                                pathpoint2.f = this.a(pathpoint2, list) * 1.5F; // Paper - use list instead of map
        """);
        source.replace("Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/stream", "");
        source.replace("before Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/if [6/7]", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call comparingInt", """
                // Paper start - remove streams
                boolean result = false;
                for (int i1 = 0, listSize = list.size(); i1 < listSize; i1++) {
                    PathDestination pathDestination = list.get(i1).getKey(); // Paper
                    if (pathDestination.f()) {
                        result = true;
                        break;
                    }
                }
                List<PathEntity> candidates = new java.util.ArrayList<>();
                if (result) {
                    for (int i1 = 0, listSize = list.size(); i1 < listSize; i1++) {
                        Map.Entry<PathDestination, BlockPosition> entry = list.get(i1);
                        PathDestination pathdestination = entry.getKey();
                        if (pathdestination.f()) {
                            PathEntity pathEntity = this.a(pathdestination.d(), entry.getValue(), true);
                            candidates.add(pathEntity);
                        }
                    }
                    if (candidates.isEmpty()) return null;
                    candidates.sort(Comparator.comparingInt(PathEntity::e));
        """);
        source.replace("head Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/block [13/16]", "after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/call comparingDouble", """
                    for (int i1 = 0, listSize = list.size(); i1 < listSize; i1++) {
                        Map.Entry<PathDestination, BlockPosition> entry = list.get(i1);
                        PathDestination pathdestination = entry.getKey();
                        PathEntity pathEntity = this.a(pathdestination.d(), entry.getValue(), false);
                        candidates.add(pathEntity);
                    }
                    if (candidates.isEmpty()) return null;
                    candidates.sort(Comparator.comparingDouble(PathEntity::l).thenComparingInt(PathEntity::e));
        """);
        source.replace("after Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)/if [6/7]", "tail Pathfinder/a(PathPoint, Map<PathDestination, BlockPosition>, float, int, float)", """
                return candidates.get(0);
                // Paper end
        """);
        source.replace("before Pathfinder/a(PathPoint, Set<PathDestination>)", "head Pathfinder/a(PathPoint, Set<PathDestination>)", """
            private float a(PathPoint pathpoint, java.util.List<java.util.Map.Entry<PathDestination, BlockPosition>> list) {
        """);
        source.replace("before Pathfinder/a(PathPoint, Set<PathDestination>)/for_loop", "after Pathfinder/a(PathPoint, Set<PathDestination>)/type_cast", """
                for (int i = 0, listSize = list.size(); i < listSize; f = Math.min(f1, f), i++) { // Paper
                    PathDestination pathdestination = list.get(i).getKey(); // Paper
        """);
    }
}
