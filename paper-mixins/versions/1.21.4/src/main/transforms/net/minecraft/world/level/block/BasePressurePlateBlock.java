package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BasePressurePlateBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BasePressurePlateBlock/entityInside(BlockState, Level, BlockPos, Entity)/logical_complement", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before BasePressurePlateBlock/checkPressed(Entity, Level, BlockPos, BlockState, int)/not_equal_to", """
        \s\s\s\s\s\s\s\s
                // CraftBukkit start - Interact Pressure Plate
                org.bukkit.World bworld = level.getWorld();
                org.bukkit.plugin.PluginManager manager = level.getCraftServer().getPluginManager();

                if (flag != flag1) {
                    org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ()), currentSignal, signalStrength);
                    manager.callEvent(eventRedstone);

                    flag1 = eventRedstone.getNewCurrent() > 0;
                    signalStrength = eventRedstone.getNewCurrent();
                }
                // CraftBukkit end
        """);
        source.replace("head BasePressurePlateBlock/getEntityCount(Level, AABB, Class<? extends Entity>)", "tail BasePressurePlateBlock/getEntityCount(Level, AABB, Class<? extends Entity>)", """
                // CraftBukkit start
                return BasePressurePlateBlock.getEntities(level, box, entityClass).size();
            }

            protected static <T extends Entity> java.util.List<T> getEntities(Level level, AABB box, Class<T> entityClass) {
                return level.getEntitiesOfClass(entityClass, box, EntitySelector.NO_SPECTATORS.and(entity -> !entity.isIgnoringBlockTriggers()));
                // CraftBukkit end
        """);
    }
}
