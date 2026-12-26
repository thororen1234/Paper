package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LingeringPotionItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LingeringPotionItem/use(Level, Player, InteractionHand)/user", """
                // Paper start
                InteractionResultHolder<ItemStack> wrapper = super.use(world, user, hand);
                if (wrapper.getResult() != net.minecraft.world.InteractionResult.FAIL) {
        """);
        source.replace("after LingeringPotionItem/use(Level, Player, InteractionHand)/plus", "tail LingeringPotionItem/use(Level, Player, InteractionHand)", """
                }
                return wrapper;
                // Paper end
        """);
    }
}
