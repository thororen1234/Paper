package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AcquirePoi implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AcquirePoi/start(ServerLevel, PathfinderMob, long)/set", """
                // Paper start - optimise POI access
                java.util.List<BlockPos> poiposes = new java.util.ArrayList<>();
                io.papermc.paper.util.PoiAccess.findNearestPoiPositions(poiManager, this.poiType.getPredicate(), predicate, entity.blockPosition(), 48, 48*48, PoiManager.Occupancy.HAS_SPACE, false, 5, poiposes);
                Set<BlockPos> set = new java.util.HashSet<>(poiposes);
                // Paper end - optimise POI access
        """);
    }
}
