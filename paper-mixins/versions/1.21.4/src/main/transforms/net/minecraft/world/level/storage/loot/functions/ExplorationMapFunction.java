package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExplorationMapFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExplorationMapFunction/run(ItemStack, LootContext)/blockPos", """
                        // Paper start - Configurable cartographer treasure maps
                        if (!level.paperConfig().environment.treasureMaps.enabled) {
                            /*
                             * NOTE: I fear users will just get a plain map as their "treasure"
                             * This is preferable to disrespecting the config.
                             */
                            return stack;
                        }
                        // Paper end - Configurable cartographer treasure maps
                        BlockPos blockPos = level.findNearestMapStructure(this.destination, BlockPos.containing(vec3), this.searchRadius, !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredLootTable.or(!this.skipKnownStructures)); // Paper - Configurable cartographer treasure maps
        """);
    }
}
