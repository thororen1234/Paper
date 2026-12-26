package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PowderSnowBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call is", """
                // Paper start - Add EntityInsideBlockEvent
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) {
                    if (entity instanceof net.minecraft.server.level.ServerPlayer player) {
                        player.resendPossiblyDesyncedDataValues(java.util.List.of(net.minecraft.world.entity.Entity.DATA_TICKS_FROZEN), player); // prevent desync on cancelled event
                    }
                    return;
                }
                // Paper end - Add EntityInsideBlockEvent
        """);
        source.replace("PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call get", """
                                // CraftBukkit - move down
        """);
        source.insert("before PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call destroyBlock", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(e, pos, Blocks.AIR.defaultBlockState(), !(serverLevel.getGameRules().get(GameRules.MOB_GRIEFING) || e instanceof Player))) {
                                return;
                            }
                            // CraftBukkit end
        """);
    }
}
