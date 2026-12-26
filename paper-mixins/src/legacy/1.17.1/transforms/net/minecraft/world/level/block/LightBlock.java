package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LightBlock/use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call cycle",
        //? if >= 1.20.4 {
            """
                    if (player.getItemInHand(hand).getItem() != Items.LIGHT || !player.mayInteract(world, pos) || !player.mayUseItemAt(pos, hit.getDirection(), player.getItemInHand(hand))) { return InteractionResult.FAIL; } // Paper - Prevent unintended light block manipulation
        """);
        //?} else {
        /*    """
                    if (player.getItemInHand(hand).getItem() != Items.LIGHT || !player.mayInteract(world, pos) || !player.mayUseItemAt(pos, hit.getDirection(), player.getItemInHand(hand))) { return InteractionResult.FAIL; } // Paper
        """);
        *///?}
    }
}
