package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DriedGhastBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DriedGhastBlock/tickWaterlogged(BlockState, ServerLevel, BlockPos, RandomSource)/call playSound", """
                    // Paper start - Call BlockGrowEvent
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, position, state.setValue(HYDRATION_LEVEL, this.getHydrationLevel(state) + 1), Block.UPDATE_CLIENTS)) {
                        return;
                    }
                    // Paper end - Call BlockGrowEvent
        """);
        source.replace("DriedGhastBlock/tickWaterlogged(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", """
                    // level.setBlock(position, state.setValue(HYDRATION_LEVEL, this.getHydrationLevel(state) + 1), Block.UPDATE_CLIENTS); // Paper - handled above
        """);
        source.insert("before DriedGhastBlock/tickWaterlogged(BlockState, ServerLevel, BlockPos, RandomSource)/call spawnGhastling", """
                    // Paper start - Call BlockFadeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, position, state.getFluidState().createLegacyBlock()).isCancelled()) {
                        return;
                    }
                    // Paper end - Call BlockFadeEvent
        """);
        source.replace("DriedGhastBlock/spawnGhastling(ServerLevel, BlockPos, BlockState)/call addFreshEntity", """
                    level.addFreshEntity(ghastling, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.REHYDRATION); // Paper - spawn reason
        """);
    }
}
