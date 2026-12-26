package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WeavingMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after WeavingMobEffect/onMobRemoved(LivingEntity, int, Entity.RemovalReason)/equal_to", "after WeavingMobEffect/onMobRemoved(LivingEntity, int, Entity.RemovalReason)/call getOnPos", """
                    this.spawnCobwebsRandomlyAround(entity, entity.level(), entity.getRandom(), entity.getOnPos()); // Paper - Fire EntityChangeBlockEvent in more places
        """);
        source.replace("before WeavingMobEffect/spawnCobwebsRandomlyAround(Level, RandomSource, BlockPos)", "head WeavingMobEffect/spawnCobwebsRandomlyAround(Level, RandomSource, BlockPos)", """
            private void spawnCobwebsRandomlyAround(LivingEntity entity, Level world, RandomSource random, BlockPos pos) { // Paper - Fire EntityChangeBlockEvent in more places
        """);
        source.insert("after WeavingMobEffect/spawnCobwebsRandomlyAround(Level, RandomSource, BlockPos)/blockPos3", """
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, blockPos3, Blocks.COBWEB.defaultBlockState())) continue; // Paper - Fire EntityChangeBlockEvent in more places
        """);
    }
}
