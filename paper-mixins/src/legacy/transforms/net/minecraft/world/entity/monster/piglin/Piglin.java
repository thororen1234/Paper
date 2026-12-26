package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Piglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Piglin/finishConversion(ServerLevel)/call forEach", """
                this.forceDrops = true; // Paper - Add missing forceDrop toggles
        """);
        source.insert("after Piglin/finishConversion(ServerLevel)/call forEach", """
                this.forceDrops = false; // Paper - Add missing forceDrop toggles
        """);
        source.replace("after Piglin/pickUpItem(ItemEntity)/item", "before Piglin/pickUpItem(ItemEntity)/call pickUpItem", """
                // this.onItemPickup(item); // Paper - EntityPickupItemEvent fixes; call in PiglinAi#pickUpItem after EntityPickupItemEvent is fired
        """);
    }
}
