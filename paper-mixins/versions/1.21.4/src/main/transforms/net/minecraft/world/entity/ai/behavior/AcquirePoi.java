package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AcquirePoi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AcquirePoi/create(Predicate<Holder<PoiType>>, MemoryModuleType<GlobalPos>, MemoryModuleType<GlobalPos>, boolean, Optional<Byte>, BiPredicate<ServerLevel, BlockPos>)/poiManager", """
                                    if (mob.getNavigation().isStuck()) mutableLong.add(200); // Paper - Perf: Wait an additional 10s to check again if they're stuck // TODO Modifies Vanilla behavior, add config option
        """);
        source.replace("AcquirePoi/create(Predicate<Holder<PoiType>>, MemoryModuleType<GlobalPos>, MemoryModuleType<GlobalPos>, boolean, Optional<Byte>, BiPredicate<ServerLevel, BlockPos>)/set", """
                                    // Paper start - optimise POI access
                                    final java.util.List<Pair<Holder<PoiType>, BlockPos>> poiposes = new java.util.ArrayList<>();
                                    io.papermc.paper.util.PoiAccess.findNearestPoiPositions(poiManager, acquirablePois, predicate1, mob.blockPosition(), 48, 48*48, PoiManager.Occupancy.HAS_SPACE, false, 5, poiposes);
                                    final Set<Pair<Holder<PoiType>, BlockPos>> set = new java.util.HashSet<>(poiposes.size());
                                    for (final Pair<Holder<PoiType>, BlockPos> poiPose : poiposes) {
                                        if (predicate.test(level, poiPose.getSecond())) {
                                            set.add(poiPose);
                                        }
                                    }
                                    // Paper end - optimise POI access
        """);
    }
}
