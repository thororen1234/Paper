package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FrogspawnBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FrogspawnBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call is", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before FrogspawnBlock/hatchFrogspawn(ServerLevel, BlockPos, RandomSource)/call destroyBlock", """
                // Paper start - Call BlockFadeEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
                    return;
                }
                // Paper end - Call BlockFadeEven
        """);
        source.replace("FrogspawnBlock/spawnTadpoles(ServerLevel, BlockPos, RandomSource)/call addFreshEntity", """
                        level.addFreshEntity(tadpole, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // Paper - use correct spawn reason
        """);
    }
}
