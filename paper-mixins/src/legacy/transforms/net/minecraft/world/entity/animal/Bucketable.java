package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bucketable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Bucketable/bucketMobPickup(Player, InteractionHand, T)/call update", "after Bucketable/bucketMobPickup(Player, InteractionHand, T)/call refreshEntityData", """
                        entity.resendPossiblyDesyncedEntityData((ServerPlayer) player); // Paper
        """);
    }
}
