package io.papermc.paper.transforms.net.minecraft.world.entity.monster.piglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Piglin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Piglin/finishConversion(ServerLevel)/call forEach", """
                this.forceDrops = true; // Paper
        """);
        source.insert("after Piglin/finishConversion(ServerLevel)/call forEach", """
                this.forceDrops = false; // Paper
        """);
        //? if >= 1.19.4 {
        source.replace("after Piglin/pickUpItem(ItemEntity)/item", "before Piglin/pickUpItem(ItemEntity)/call pickUpItem", """
                // this.onItemPickup(item); // Paper - call in PiglinAi#pickUpItem after EntityPickupItemEvent is fired
        """);
        //?}
    }
}
