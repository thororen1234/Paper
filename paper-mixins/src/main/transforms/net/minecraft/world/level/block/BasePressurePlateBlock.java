package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BasePressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BasePressurePlateBlock/entityInside(BlockState, Level, BlockPos, Entity, InsideBlockEffectApplier, boolean)/call isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before BasePressurePlateBlock/checkPressed(Entity, Level, BlockPos, BlockState, int)/not_equal_to", """

                // Paper start - Call BlockRedstoneEvent
                if (oldSignal != signal) {
                    org.bukkit.event.block.BlockRedstoneEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldSignal, signal);

                    signal = event.getNewCurrent();
                    isPressed = signal > 0;
                }
                // Paper end - Call BlockRedstoneEvent

        """);
        source.replace("BasePressurePlateBlock/getEntityCount(Level, AABB, Class<? extends Entity>)/call and", """
                // CraftBukkit start
                return BasePressurePlateBlock.getEntities(level, entityDetectionBox, entityClass).size();
            }

            protected static <T extends Entity> java.util.List<T> getEntities(Level level, AABB box, Class<T> entityClass) {
                return level.getEntitiesOfClass(entityClass, box, EntitySelector.NO_SPECTATORS.and(e -> !e.isIgnoringBlockTriggers()));
                // CraftBukkit end
        """);
    }
}
