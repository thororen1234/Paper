package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestBedSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NearestBedSensor/doTick(ServerLevel, Mob)/set", "after NearestBedSensor/doTick(ServerLevel, Mob)/path", """
                    // Paper start - optimise POI access
                    java.util.List<Pair<Holder<PoiType>, BlockPos>> poiposes = new java.util.ArrayList<>();
                    // don't ask me why it's unbounded. ask mojang.
                    io.papermc.paper.util.PoiAccess.findAnyPoiPositions(poiManager, type -> type.is(PoiTypes.HOME), predicate, entity.blockPosition(), 48, PoiManager.Occupancy.ANY, false, Integer.MAX_VALUE, poiposes);
                    Path path = AcquirePoi.findPathToPois(entity, new java.util.HashSet<>(poiposes));
                    // Paper end - optimise POI access
        """);
    }
}
