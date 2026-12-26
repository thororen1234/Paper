package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeverBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeverBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/call pull", """
                    // Paper start - Call BlockRedstoneEvent
                    boolean wasPowered = stateBefore.getValue(POWERED);
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, !wasPowered)) {
                        return InteractionResult.SUCCESS;
                    }
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("before LeverBlock/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call pull", """
                    // Paper start - Call BlockRedstoneEvent
                    boolean wasPowered = state.getValue(POWERED);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBinaryRedstoneChange(level, pos, !wasPowered)) {
                    // Paper end - Call BlockRedstoneEvent
        """);
        source.insert("after LeverBlock/onExplosionHit(BlockState, ServerLevel, BlockPos, Explosion, BiConsumer<ItemStack, BlockPos>)/call pull", """
                    } // Paper - Call BlockRedstoneEvent
        """);
    }
}
