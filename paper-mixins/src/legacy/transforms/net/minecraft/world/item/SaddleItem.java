package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaddleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before SaddleItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call equipSaddle", "before SaddleItem/interactLivingEntity(ItemStack, Player, LivingEntity, InteractionHand)/call position",
        //? if >= 1.20.4 {
            """
                        saddleable.equipSaddle(SoundSource.NEUTRAL, stack.copyWithCount(1)); // Paper - Fix saddles losing nbt data - MC-191591
        """);
        //?} else {
        /*    """
                            saddleable.equipSaddle(SoundSource.NEUTRAL, stack.copyWithCount(1)); // Paper - Fix saddles losing nbt data - MC-191591
        """);
        *///?}
    }
}
