package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BowItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BowItem/releaseUsing(ItemStack, Level, LivingEntity, int)/call shoot", """
                        this.shoot(serverLevel, player, player.getUsedItemHand(), itemStack, firedProjectiles, pow * 3.0F, 1.0F, pow == 1.0F, null, pow); // Paper - Pass draw strength
        """);
    }
}
