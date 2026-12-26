package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SplashPotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after SplashPotionItem/use(Level, Player, InteractionHand)/user", """
                // Paper start
                InteractionResultHolder<ItemStack> wrapper = super.use(world, user, hand);
                if (wrapper.getResult() != net.minecraft.world.InteractionResult.FAIL) {
        """);
        source.replace("after SplashPotionItem/use(Level, Player, InteractionHand)/plus", "tail SplashPotionItem/use(Level, Player, InteractionHand)", """
                }
                return wrapper;
                // Paper end
        """);
    }
}
