package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherSkullBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("WitherSkullBlock/checkSpawn(Level, BlockPos)/call getBlockEntity", """
                if (!level.captureBlockStates && level.getBlockEntity(pos) instanceof SkullBlockEntity placedSkull) { // CraftBukkit
        """);
        source.replace("WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call clearPatternBlocks", """
                                // CarvedPumpkinBlock.clearPatternBlocks(level, match); // CraftBukkit - move down
        """);
        source.insert("after WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call makeInvulnerable", """
                                // Paper start
                                if (!new io.papermc.paper.event.entity.EntityConstructEvent(witherBoss.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.getMatchingBlocks(level, match)).callEvent()) {
                                    return;
                                }
                                // Paper end
                                // CraftBukkit start
                                if (!level.addFreshEntity(witherBoss, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BUILD_WITHER)) {
                                    return;
                                }
                                CarvedPumpkinBlock.clearPatternBlocks(level, match); // CraftBukkit - from above
                                // CraftBukkit end
        """);
        source.replace("WitherSkullBlock/checkSpawn(Level, BlockPos, SkullBlockEntity)/call addFreshEntity", """
                                // level.addFreshEntity(witherBoss); // CraftBukkit - moved up
        """);
    }
}
