package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot.functions;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExplorationMapFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("ExplorationMapFunction/run(ItemStack, LootContext)/use this [1/5]", """
                    // Paper start - Configurable cartographer treasure maps
                    // Simple heuristic for determining if this function is running in the context of a villager selecting
                    // an item for its offers. Technically other callers could satisfiy this but this minimises the diff and
                    // works for all plain vanilla usecases.
                    final boolean runningForVillagerTrade = context.hasParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED)
                        && context.getOptional(LootContextParams.THIS_ENTITY) instanceof net.minecraft.world.entity.npc.villager.AbstractVillager;
                    if (!level.paperConfig().environment.treasureMaps.enabled) {
                        /*
                         * NOTE: I fear users will just get a plain map as their "treasure"
                         * This is preferable to disrespecting the config.
                         */
                        return runningForVillagerTrade ? ItemStack.EMPTY : itemStack;
                    }
                    final boolean shouldSkipKnownStructures = runningForVillagerTrade
                        ? !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredVillager
                        : !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredLootTable.or(!this.skipKnownStructures);
                    // Paper end - Configurable cartographer treasure maps
                    if (shouldSkipKnownStructures) { // Paper - Configurable cartographer treasure maps
            """);
        } else {
            source.replace("ExplorationMapFunction/run(ItemStack, LootContext)/use this [1/5]", """
                    // Paper start - Configurable cartographer treasure maps
                    // Simple heuristic for determining if this function is running in the context of a villager selecting
                    // an item for its offers. Technically other callers could satisfiy this but this minimises the diff and
                    // works for all plain vanilla usecases.
                    final boolean runningForVillagerTrade = context.hasParameter(LootContextParams.ADDITIONAL_COST_COMPONENT_ALLOWED)
                        && context.getOptional(LootContextParams.THIS_ENTITY) instanceof net.minecraft.world.entity.npc.villager.AbstractVillager;
                    if (!level.paperConfig().environment.treasureMaps.enabled) {
                        /*
                         * NOTE: I fear users will just get a plain map as their "treasure"
                         * This is preferable to disrespecting the config.
                         */
                        return runningForVillagerTrade ? ItemStack.EMPTY : itemStack;
                    }
                    final boolean shouldSkipKnownStructures = runningForVillagerTrade
                        ? !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredVillager && this.skipKnownStructures
                        : !level.paperConfig().environment.treasureMaps.findAlreadyDiscoveredLootTable.or(!this.skipKnownStructures);
                    // Paper end - Configurable cartographer treasure maps
                    if (shouldSkipKnownStructures) { // Paper - Configurable cartographer treasure maps
            """);
        }
        source.replace("ExplorationMapFunction/run(ItemStack, LootContext)/call findNearestMapStructure", """
                BlockPos nearestMapStructure = level.findNearestMapStructure(this.destination, lootBlockPos, this.searchRadius, shouldSkipKnownStructures); // Paper - Configurable cartographer treasure maps
        """);
    }
}
