package io.papermc.paper.transforms.net.minecraft.world.entity.npc;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VillagerTrades implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("VillagerTrades/TreasureMapForEmeralds/getOffer(Entity, RandomSource)/blockPos", """
                        if (!serverLevel.paperConfig().environment.treasureMaps.enabled) return null; // Paper - Configurable cartographer treasure maps
                        BlockPos blockPos = serverLevel.findNearestMapStructure(this.destination, trader.blockPosition(), 100, !serverLevel.paperConfig().environment.treasureMaps.findAlreadyDiscoveredVillager); // Paper - Configurable cartographer treasure maps
        """);
    }
}
