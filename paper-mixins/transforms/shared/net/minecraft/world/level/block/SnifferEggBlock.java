package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnifferEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)", """
            // Paper start - Call BlockFadeEvent
            private void rescheduleTick(ServerLevel level, BlockPos pos) {
                int baseDelay = hatchBoost(level, pos) ? level.paperConfig().entities.sniffer.boostedHatchTime.or(BOOSTED_HATCH_TIME_TICKS) : level.paperConfig().entities.sniffer.hatchTime.or(REGULAR_HATCH_TIME_TICKS); // Paper - Configure sniffer egg hatch time
                level.scheduleTick(pos, this, (baseDelay / 3) + level.getRandom().nextInt(RANDOM_HATCH_OFFSET_TICKS));
                // reschedule to avoid being stuck here and behave like the other calls (see #onPlace)
            }
            // Paper end - Call BlockFadeEvent

        """);
        source.insert("before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access SNIFFER_EGG_CRACK", """
                    // Paper start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, position, state.setValue(HATCH, this.getHatchLevel(state) + 1), Block.UPDATE_CLIENTS)) {
                        this.rescheduleTick(level, position);
                        return;
                    }
                    // Paper end
        """);
        source.replace("SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", "");
        source.insert("before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access SNIFFER_EGG_HATCH", """
                    // Paper start - Call BlockFadeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, position, state.getFluidState().createLegacyBlock()).isCancelled()) {
                        this.rescheduleTick(level, position);
                        return;
                    }
                    // Paper end - Call BlockFadeEvent
        """);
        source.replace("SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call addFreshEntity", """
                        level.addFreshEntity(sniffer, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // Paper - use correct spawn reason
        """);
        source.replace("SnifferEggBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/hatchTime", """
                int hatchTime = boosted ? level.paperConfig().entities.sniffer.boostedHatchTime.or(BOOSTED_HATCH_TIME_TICKS) : level.paperConfig().entities.sniffer.hatchTime.or(REGULAR_HATCH_TIME_TICKS); // Paper
        """);
    }
}
