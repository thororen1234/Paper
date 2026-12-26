package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PowderSnowBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity)/call is", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity)/use Player", """
                        // CraftBukkit - move down
        """);
        source.insert("before PowderSnowBlock/entityInside(BlockState, Level, BlockPos, Entity)/call destroyBlock", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entity, pos, Blocks.AIR.defaultBlockState(), !(serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || entity instanceof Player))) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
