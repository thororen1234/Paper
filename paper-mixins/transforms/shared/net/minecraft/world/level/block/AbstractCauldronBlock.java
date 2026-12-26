package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AbstractCauldronBlock/useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)/call interact", """
                return behavior.interact(state, level, pos, player, hand, itemStack, hitResult.getDirection()); // Paper - pass hit direction
        """);
    }
}
