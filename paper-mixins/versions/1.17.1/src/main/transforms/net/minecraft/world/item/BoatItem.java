package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BoatItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BoatItem/use(Level, Player, InteractionHand)/call setYRot", "after BoatItem/use(Level, Player, InteractionHand)/unary_minus", """
                        if (!world.noCollision(entityboat, entityboat.getBoundingBox())) { // Paper
        """);
    }
}
