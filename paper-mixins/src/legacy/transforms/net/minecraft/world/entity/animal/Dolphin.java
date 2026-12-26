package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Dolphin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after Dolphin/PlayWithItemsGoal/drop(ItemStack)/plus", "after Dolphin/PlayWithItemsGoal/drop(ItemStack)/call addFreshEntity",
        //? if >= 1.20.4 {
            """
                        Dolphin.this.spawnAtLocation(entityitem); // Paper - Call EntityDropItemEvent
        """);
        //?} else {
        /*    """
                        Dolphin.this.spawnAtLocation(entityitem); // Paper - call EntityDropItemEvent
        """);
        *///?}
    }
}
