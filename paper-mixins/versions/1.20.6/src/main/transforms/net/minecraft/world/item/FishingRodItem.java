package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FishingRodItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("FishingRodItem/use(Level, Player, InteractionHand)/call retrieve", """
                        i = user.fishing.retrieve(hand, itemstack); // Paper - Add hand parameter to PlayerFishEvent
        """);
    }
}
