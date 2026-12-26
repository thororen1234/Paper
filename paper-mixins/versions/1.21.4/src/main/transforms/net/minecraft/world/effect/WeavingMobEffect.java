package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeavingMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WeavingMobEffect/onMobRemoved(ServerLevel, LivingEntity, int, Entity.RemovalReason)/use this", """
                    this.spawnCobwebsRandomlyAround(level, entity.getRandom(), entity.blockPosition(), entity); // Paper - Fire EntityChangeBlockEvent in more places
        """);
        source.replace("before WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)", "after WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)/pos", """
            private void spawnCobwebsRandomlyAround(ServerLevel level, RandomSource random, BlockPos pos, LivingEntity entity) { // Paper - Fire EntityChangeBlockEvent in more places
        """);
        source.insert("before WeavingMobEffect/spawnCobwebsRandomlyAround(ServerLevel, RandomSource, BlockPos)/use Blocks", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPosx, Blocks.COBWEB.defaultBlockState())) continue; // Paper - Fire EntityChangeBlockEvent in more places
        """);
    }
}
