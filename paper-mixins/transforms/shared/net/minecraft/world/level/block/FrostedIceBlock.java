package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrostedIceBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call fewerNeigboursThan", """
                    if (!level.paperConfig().environment.frostedIce.enabled) return; // Paper - Frosted ice options
            """);
            source.replace("FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt [2/3]", """
                                    level.scheduleTick(neighborPos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
            """);
            source.replace("FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call nextInt [3/3]", """
                    level.scheduleTick(pos, this, Mth.nextInt(random, level.paperConfig().environment.frostedIce.delay.min, level.paperConfig().environment.frostedIce.delay.max)); // Paper - Frosted ice options
            """);
            source.insert("before FrostedIceBlock/slightlyMelt(BlockState, Level, BlockPos)/call setBlock", """
                        // Paper start - FrostedIce BlockFadeEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, state.setValue(AGE, age + 1)).isCancelled()) {
                            return false;
                        }
                        // Paper end - FrostedIce BlockFadeEvent
            """);
        } else {
            source.insert("before FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call slightlyMelt", """
                    if (!level.paperConfig().environment.frostedIce.enabled) return; // Paper - Frosted ice options
            """);
            source.replace("FrostedIceBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call scheduleTick", """
                        level.scheduleTick(pos, this, this.getTickDelay(random, level)); // Paper - configurable tick delay
            """);
            source.replace("before FrostedIceBlock/getTickDelay(RandomSource)/random", "after FrostedIceBlock/getTickDelay(RandomSource)/call nextInt", """
                // Paper start - configurable tick delay
                protected int getTickDelay(final RandomSource random, final ServerLevel serverLevel) {
                    return Mth.nextInt(random, serverLevel.paperConfig().environment.frostedIce.delay.min, serverLevel.paperConfig().environment.frostedIce.delay.max);
                // Paper - Frosted ice options
            """);
        }
    }
}
