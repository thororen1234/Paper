package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeavingMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WeavingMobEffect/onMobRemoved(ServerLevel, LivingEntity, int, Entity.RemovalReason)/call getRandom", """
                    this.spawnCobwebsRandomlyAround(level, mob.getRandom(), mob.blockPosition(), mob); // Paper - Fire EntityChangeBlockEvent in more places
        """);
        if (source.version().equals("26.3")) {
            source.replace("WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)/pos", """
                private void spawnCobwebsRandomlyAround(final ServerLevel level, final RandomSource random, final BlockPos pos, LivingEntity entity) { // Paper - Fire EntityChangeBlockEvent in more places
            """);
        } else {
            source.replace("WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)/pos", """
                private void spawnCobwebsRandomlyAround(final ServerLevel level, final RandomSource random, final BlockPos pos, final LivingEntity entity) { // Paper - Fire EntityChangeBlockEvent in more places
            """);
        }
        source.insert("before WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)/call setBlockAndUpdate", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos, Blocks.COBWEB.defaultBlockState())) continue; // Paper - Fire EntityChangeBlockEvent in more places
        """);
    }
}
