package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HarvestFarmland implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "HarvestFarmland/tick(ServerLevel, Villager, long)/access AIR",
            //?} else {
            /*"before HarvestFarmland/tick(ServerLevel, Villager, long)/access AIR", "before HarvestFarmland/tick(ServerLevel, Villager, long)/call destroyBlock",
            *///?}
            """
                            if (CraftEventFactory.callEntityChangeBlockEvent(entity, this.aboveFarmlandPos, iblockdata.getFluidState().createLegacyBlock())) { // CraftBukkit // Paper - fix wrong block state
        """);
    }
}
