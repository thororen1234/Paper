package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExplorationMapFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExplorationMapFunction/run(ItemStack, LootContext)/blockPos", """
                        // Paper start
                        if (!serverLevel.paperConfig.enableTreasureMaps) {
                            /*
                             * NOTE: I fear users will just get a plain map as their "treasure"
                             * This is preferable to disrespecting the config.
                             */
                            return stack;
                        }
                        // Paper end
                        BlockPos blockPos = serverLevel.findNearestMapFeature(this.destination, new BlockPos(vec3), this.searchRadius, serverLevel.paperConfig.treasureMapsAlreadyDiscoveredLootTable == null ? this.skipKnownStructures : serverLevel.paperConfig.treasureMapsAlreadyDiscoveredLootTable); // Paper
        """);
    }
}
