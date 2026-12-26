package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkullBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)", """
                if (level.captureBlockStates) return; // CraftBukkit
        """);
        source.replace("WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call clearPatternBlocks", """
                                // CarvedPumpkinBlock.clearPatternBlocks(level, blockPatternMatch); // CraftBukkit - move down
        """);
        source.insert("after WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call makeInvulnerable", """
                                // CraftBukkit start
                                if (!level.addFreshEntity(witherBoss, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_WITHER)) {
                                    return;
                                }
                                CarvedPumpkinBlock.clearPatternBlocks(level, blockPatternMatch); // CraftBukkit - from above
                                // CraftBukkit end
        """);
        source.replace("WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call addFreshEntity", """
                                // level.addFreshEntity(witherBoss); // CraftBukkit - moved up
        """);
    }
}
