package io.papermc.paper.transforms.net.minecraft.core.cauldron;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CauldronInteraction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CauldronInteraction/var0", """
            CauldronInteraction DEFAULT = (var0, var1, var2, var3, var4, var5, var6) -> InteractionResult.TRY_WITH_EMPTY_HAND; // Paper - add hitDirection
        """);
        source.replace("CauldronInteraction/interact(BlockState, Level, BlockPos, Player, InteractionHand, ItemStack)", """
            InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack itemInHand, net.minecraft.core.Direction hitDirection); // Paper - add hitDirection
        """);
    }
}
