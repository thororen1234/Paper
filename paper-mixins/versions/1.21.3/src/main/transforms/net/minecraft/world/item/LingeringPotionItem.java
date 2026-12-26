package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LingeringPotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head LingeringPotionItem/use(Level, Player, InteractionHand)/block", """
                // Paper start - PlayerLaunchProjectileEvent
                final InteractionResult wrapper = super.use(world, user, hand);
                if (wrapper instanceof InteractionResult.Fail) return wrapper;
                // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("before LingeringPotionItem/use(Level, Player, InteractionHand)/return", "tail LingeringPotionItem/use(Level, Player, InteractionHand)", """
                return wrapper; // Paper - PlayerLaunchProjectileEvent
        """);
    }
}
