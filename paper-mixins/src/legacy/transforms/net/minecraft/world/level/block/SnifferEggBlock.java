package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SnifferEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)", """
            // Paper start - Call BlockFadeEvent
            private void rescheduleTick(ServerLevel world, BlockPos pos) {
                int baseDelay = hatchBoost(world, pos) ? world.paperConfig().entities.sniffer.boostedHatchTime.or(BOOSTED_HATCH_TIME_TICKS) : world.paperConfig().entities.sniffer.hatchTime.or(REGULAR_HATCH_TIME_TICKS); // Paper - Configure sniffer egg hatch time
                world.scheduleTick(pos, this, (baseDelay / 3) + world.random.nextInt(RANDOM_HATCH_OFFSET_TICKS));
                // reschedule to avoid being stuck here and behave like the other calls (see #onPlace)
            }
            // Paper end - Call BlockFadeEvent

        """);
        source.insert(
            //? if >= 1.21.3 {
            "before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access SNIFFER_EGG_CRACK",
            //?} else {
            /*"after SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/logical_complement",
            *///?}
            """
                    // Paper start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(world, pos, state.setValue(HATCH, Integer.valueOf(this.getHatchLevel(state) + 1)), 2)) {
                        this.rescheduleTick(world, pos);
                        return;
                    }
                    // Paper end
        """);
        //? if >= 1.21.3 {
        source.replace("SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/use HATCH", "");
        //?} else {
        /*source.replace("SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/int_literal", "");
        *///?}
        source.insert("before SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/access SNIFFER_EGG_HATCH", """
                    // Paper start - Call BlockFadeEvent
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(world, pos, state.getFluidState().createLegacyBlock()).isCancelled()) {
                        this.rescheduleTick(world, pos);
                        return;
                    }
                    // Paper end - Call BlockFadeEvent
        """);
        source.replace(
            //? if >= 1.21.3 {
            "SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call addFreshEntity",
            //?} else {
            /*"after SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call x", "after SnifferEggBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call addFreshEntity",
            *///?}
            """
                        world.addFreshEntity(sniffer, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // Paper - use correct spawn reason
        """);
        source.replace("SnifferEggBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/i", """
                int i = bl ? world.paperConfig().entities.sniffer.boostedHatchTime.or(BOOSTED_HATCH_TIME_TICKS) : world.paperConfig().entities.sniffer.hatchTime.or(REGULAR_HATCH_TIME_TICKS); // Paper
        """);
    }
}
