package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightBlock/createBlockStateDefinition(StateDefinition.Builder<Block, BlockState>)", """
            // Paper start - prevent unintended light block manipulation
            @Override
            protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit) {
                if (player.getItemInHand(hand).getItem() != Items.LIGHT || (world instanceof final net.minecraft.server.level.ServerLevel serverLevel && !player.mayInteract(serverLevel, pos)) || !player.mayUseItemAt(pos, hit.getDirection(), player.getItemInHand(hand))) { return net.minecraft.world.InteractionResult.PASS; } // Paper - Prevent unintended light block manipulation
                return super.useItemOn(stack, state, world, pos, player, hand, hit);
            }
            // Paper end - prevent unintended light block manipulation
        """);
    }
}
