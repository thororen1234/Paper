package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AcquirePoi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AcquirePoi/create(Predicate<Holder<PoiType>>, MemoryModuleType<GlobalPos>, MemoryModuleType<GlobalPos>, boolean, Optional<Byte>)/set", """
                                // Paper start - optimise POI access
                                java.util.List<Pair<Holder<PoiType>, BlockPos>> poiposes = new java.util.ArrayList<>();
                                io.papermc.paper.util.PoiAccess.findNearestPoiPositions(poiManager, poiPredicate, predicate2, entity.blockPosition(), 48, 48*48, PoiManager.Occupancy.HAS_SPACE, false, 5, poiposes);
                                Set<Pair<Holder<PoiType>, BlockPos>> set = new java.util.HashSet<>(poiposes);
                                // Paper end - optimise POI access
        """);
    }
}
