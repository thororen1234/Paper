package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvedPumpkinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)", "after CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/use clearPatternBlocks", """
                // clearPatternBlocks(level, patternMatch); // CraftBukkit - moved down
        """);
        source.replace("CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/call addFreshEntity", """
                if (!level.addFreshEntity(golem, (golem.getType() == EntityType.SNOW_GOLEM) ? org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN : org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM)) {
                    return;
                }
                clearPatternBlocks(level, patternMatch); // CraftBukkit - from above
                // CraftBukkit end
        """);
    }
}
