package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Piglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Piglin/finishConversion(ServerLevel)/itemstack", """
                this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("before Piglin/finishConversion(ServerLevel)/use super", """
                this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("head Piglin/pickUpItem(ServerLevel, ItemEntity)/block", "after Piglin/pickUpItem(ServerLevel, ItemEntity)/call onItemPickup", """
                // this.onItemPickup(itemEntity); // Paper - EntityPickupItemEvent fixes; call in PiglinAi#pickUpItem after EntityPickupItemEvent is fired
        """);
    }
}
