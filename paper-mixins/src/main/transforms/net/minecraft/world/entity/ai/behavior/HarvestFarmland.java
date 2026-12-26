package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HarvestFarmland implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before HarvestFarmland/tick(ServerLevel, Villager, long)/call destroyBlock", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(body, this.aboveFarmlandPos, blockState.getFluidState().createLegacyBlock())) { // CraftBukkit // Paper - fix wrong block state
        """);
        source.insert("after HarvestFarmland/tick(ServerLevel, Villager, long)/call destroyBlock", "                    } // CraftBukkit\n");
        source.insert("before HarvestFarmland/tick(ServerLevel, Villager, long)/call setBlockAndUpdate", """
                                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(body, this.aboveFarmlandPos, place)) { // CraftBukkit
        """);
        source.insert("after HarvestFarmland/tick(ServerLevel, Villager, long)/use ok [1/2]", "                            } // CraftBukkit\n");
    }
}
