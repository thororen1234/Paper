package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvedPumpkinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/if", "before CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/return", """
                // Paper start - correct spawn reason
                final SpawnReason spawnReason;
                if (entity.getType() == EntityType.SNOW_GOLEM) {
                    spawnReason = SpawnReason.BUILD_SNOWMAN;
                } else if (entity.getType() == EntityType.IRON_GOLEM) {
                    spawnReason = SpawnReason.BUILD_IRONGOLEM;
                } else {
                    spawnReason = SpawnReason.DEFAULT;
                }
                if (!world.addFreshEntity(entity, spawnReason)) {
                // Paper end
        """);
    }
}
