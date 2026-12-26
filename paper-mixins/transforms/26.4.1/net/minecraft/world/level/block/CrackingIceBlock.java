package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CrackingIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CrackingIceBlock/propagateMelting(ServerLevel, BlockPos, RandomSource)/call scheduleTick", """
                        level.scheduleTick(neighborPos, this, this.getTickDelay(random, level)); // Paper - configurable tick delay
        """);
        source.insert("before CrackingIceBlock/slightlyMelt(BlockState, Level, BlockPos)/call getValue", """
                // Paper start - Pass entity who triggered the melting for EntityChangeBlockEvent
                return this.slightlyMelt(state, level, pos, null);
            }
            protected boolean slightlyMelt(final BlockState state, final Level level, final BlockPos pos, final net.minecraft.world.entity.@Nullable Entity entity) {
                // Paper end - Pass entity who triggered the melting for EntityChangeBlockEvent
        """);
        source.insert("before CrackingIceBlock/slightlyMelt(BlockState, Level, BlockPos)/call setBlock", """
                    // Paper start - EntityChangeBlockEvent/BlockFadeEvent
                    if (entity != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, state.setValue(AGE, age + 1))) {
                        return false;
                    }
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, state.setValue(AGE, age + 1)).isCancelled()) {
                        return false;
                    }
                    // Paper end - EntityChangeBlockEvent/BlockFadeEvent
        """);
        source.replace("CrackingIceBlock/getTickDelay(RandomSource)", """
            protected abstract int getTickDelay(final RandomSource random, final ServerLevel serverLevel); // Paper - configurable tick delay
        """);
    }
}
