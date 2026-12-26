package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightBlock/createBlockStateDefinition(StateDefinition.Builder<Block, BlockState>)", """
            // Paper start - prevent unintended light block manipulation
            @Override
            protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult) {
                if (player.getItemInHand(hand).getItem() != Items.LIGHT || (level instanceof final net.minecraft.server.level.ServerLevel serverLevel && !player.mayInteract(serverLevel, pos)) || !player.mayUseItemAt(pos, hitResult.getDirection(), player.getItemInHand(hand))) { return net.minecraft.world.InteractionResult.PASS; } // Paper - Prevent unintended light block manipulation
                return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
            }
            // Paper end - prevent unintended light block manipulation
        """);
    }
}
