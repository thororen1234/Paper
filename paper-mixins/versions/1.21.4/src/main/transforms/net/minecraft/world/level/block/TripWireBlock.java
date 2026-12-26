package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TripWireBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head TripWireBlock/getStateForPlacement(BlockPlaceContext)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return this.defaultBlockState(); // Paper - place tripwire without updating
        """);
        source.insert("head TripWireBlock/updateShape(BlockState, LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)/block", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return state; // Paper - prevent tripwire from updating
        """);
        source.insert("before TripWireBlock/onPlace(BlockState, Level, BlockPos, BlockState, boolean)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("before TripWireBlock/onRemove(BlockState, Level, BlockPos, BlockState, boolean)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("before TripWireBlock/playerWillDestroy(Level, BlockPos, BlockState, Player)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return state; // Paper - prevent disarming tripwires
        """);
        source.insert("head TripWireBlock/updateSource(Level, BlockPos, BlockState)", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent adjacent tripwires from updating
        """);
        source.insert("before TripWireBlock/entityInside(BlockState, Level, BlockPos, Entity)/access isClientSide", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent tripwires from detecting collision
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before TripWireBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/if", """
                if (io.papermc.paper.configuration.GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) return; // Paper - prevent tripwire pressed check
        """);
        source.insert("before TripWireBlock/checkPressed(Level, BlockPos, List<? extends Entity>)/not_equal_to", """
                // CraftBukkit start - Call interact even when triggering connected tripwire
                if (poweredValue != flag && flag && blockState.getValue(TripWireBlock.ATTACHED)) {
                    org.bukkit.World bworld = level.getWorld();
                    org.bukkit.plugin.PluginManager manager = level.getCraftServer().getPluginManager();
                    org.bukkit.block.Block block = bworld.getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    boolean allowed = false;

                    // If all the events are cancelled block the tripwire trigger, else allow
                    for (Object object : entities) {
                        if (object != null) {
                            org.bukkit.event.Cancellable cancellable;

                            if (object instanceof Player) {
                                cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) object, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                            } else if (object instanceof Entity) {
                                cancellable = new org.bukkit.event.entity.EntityInteractEvent(((Entity) object).getBukkitEntity(), block);
                                manager.callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                            } else {
                                continue;
                            }

                            if (!cancellable.isCancelled()) {
                                allowed = true;
                                break;
                            }
                        }
                    }

                    if (!allowed) {
                        return;
                    }
                }
                // CraftBukkit end

        """);
    }
}
