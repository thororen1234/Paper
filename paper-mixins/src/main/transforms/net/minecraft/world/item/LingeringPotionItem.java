package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LingeringPotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LingeringPotionItem/use(Level, Player, InteractionHand)/call playSound", """
                // Paper start - PlayerLaunchProjectileEvent
                final InteractionResult wrapper = super.use(level, player, hand);
                if (wrapper instanceof InteractionResult.Fail) return wrapper;
                // Paper end - PlayerLaunchProjectileEvent
        """);
        source.replace("LingeringPotionItem/use(Level, Player, InteractionHand)/call use", "        return wrapper; // Paper - PlayerLaunchProjectileEvent\n");
    }
}
