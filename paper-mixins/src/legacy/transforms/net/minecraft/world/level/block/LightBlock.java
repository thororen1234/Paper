package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightBlock/createBlockStateDefinition(StateDefinition.Builder<Block, BlockState>)", """

            // Paper start - prevent unintended light block manipulation
            @Override
            protected net.minecraft.world.ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level world, final BlockPos pos, final Player player, final net.minecraft.world.InteractionHand hand, final BlockHitResult hit) {
                if (player.getItemInHand(hand).getItem() != Items.LIGHT || !player.mayInteract(world, pos) || !player.mayUseItemAt(pos, hit.getDirection(), player.getItemInHand(hand))) { return net.minecraft.world.ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; } // Paper - Prevent unintended light block manipulation
                return super.useItemOn(stack, state, world, pos, player, hand, hit);
            }
            // Paper end - prevent unintended light block manipulation
        """);
    }
}
