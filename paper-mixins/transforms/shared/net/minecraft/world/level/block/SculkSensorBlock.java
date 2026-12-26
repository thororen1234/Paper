package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SculkSensorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SculkSensorBlock/stepOn(Level, BlockPos, BlockState, Entity)/call position", """
                    // CraftBukkit start
                    org.bukkit.event.Cancellable cancellable;
                    if (entity instanceof net.minecraft.world.entity.player.Player player) {
                        cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent(player, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                    } else {
                        cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                        level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                    }
                    if (cancellable.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("SculkSensorBlock/canActivate(BlockState)/call getPhase", """
                return state.getBlock() instanceof SculkSensorBlock && getPhase(state) == SculkSensorPhase.INACTIVE; // Paper - Check for a valid type
        """);
        source.insert("before SculkSensorBlock/deactivate(Level, BlockPos, BlockState)/call setValue", """
                // Paper start - Call BlockRedstoneEvent
                int newCurrent = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(POWER), 0).getNewCurrent();
                if (newCurrent > 0) {
                    level.setBlock(pos, state.setValue(POWER, newCurrent), Block.UPDATE_ALL);
                    return;
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        source.replace("SculkSensorBlock/activate(Entity, Level, BlockPos, BlockState, int, int)/calculatedPower", """
                int calculatedPower, // Paper - remove final
        """);
        source.insert("before SculkSensorBlock/activate(Entity, Level, BlockPos, BlockState, int, int)/call setValue", """
                // Paper start - Call BlockRedstoneEvent
                calculatedPower = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, state.getValue(POWER), calculatedPower).getNewCurrent();
                if (calculatedPower == 0) {
                    return;
                }
                // Paper end - Call BlockRedstoneEvent
        """);
        if (source.version().equals("26.3")) {
            source.insert("before SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                    // CraftBukkit start - Delegate to getExpDrop
                }

                @Override
                public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack tool, final boolean dropExperience) {
            """);
            source.replace("SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                        return this.tryDropExperience(level, pos, tool, ConstantInt.of(5));
            """);
            source.insert("after SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """

                    return 0;
                    // CraftBukkit end
            """);
        }
    }
}
