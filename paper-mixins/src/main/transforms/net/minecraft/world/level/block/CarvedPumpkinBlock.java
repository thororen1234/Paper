package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CarvedPumpkinBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CarvedPumpkinBlock/trySpawnGolem(Level, BlockPos)/call replaceCopperBlockWithChest", """
                        if (!copperGolem.valid) return; // Paper - entityspawnevent - entity was not added to the world so prevent world mutation
        """);
        source.replace("CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/call clearPatternBlocks", """
                // clearPatternBlocks(level, patternMatch); // Paper - moved down
        """);
        source.replace("CarvedPumpkinBlock/spawnGolemInWorld(Level, BlockPattern.BlockPatternMatch, Entity, BlockPos)/call addFreshEntity", """
                // Paper start
                if (!new io.papermc.paper.event.entity.EntityConstructEvent(golem.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.getMatchingBlocks(level, match)).callEvent()) {
                    return;
                }
                org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason spawnReason;
                if (golem.getType() == net.minecraft.world.entity.EntityTypes.SNOW_GOLEM) {
                    spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN;
                } else if (golem.getType() == net.minecraft.world.entity.EntityTypes.COPPER_GOLEM) {
                    spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_COPPERGOLEM;
                } else {
                    spawnReason = org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM;
                }
                if (!level.addFreshEntity(golem, spawnReason)) {
                    return;
                }
                // Paper end
                clearPatternBlocks(level, match); // Paper - from above
        """);
    }
}
