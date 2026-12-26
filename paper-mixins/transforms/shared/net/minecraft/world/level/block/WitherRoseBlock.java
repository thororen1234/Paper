package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WitherRoseBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before WitherRoseBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/serverLevel", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.replace("WitherRoseBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call addEffect", """
                    livingEntity.addEffect(this.getBeeInteractionEffect(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.WITHER_ROSE); // CraftBukkit
        """);
    }
}
