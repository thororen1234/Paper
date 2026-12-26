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
                        cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ()));
                        level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                    }
                    if (cancellable.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("head SculkSensorBlock/canActivate(BlockState)", "tail SculkSensorBlock/canActivate(BlockState)", """
                return state.getBlock() instanceof SculkSensorBlock &&  getPhase(state) == SculkSensorPhase.INACTIVE; // Paper - Check for a valid type
        """);
        source.insert("head SculkSensorBlock/deactivate(Level, BlockPos, BlockState)", """
                // CraftBukkit start
                org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), state.getValue(SculkSensorBlock.POWER), 0);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                if (eventRedstone.getNewCurrent() > 0) {
                    level.setBlock(pos, state.setValue(SculkSensorBlock.POWER, eventRedstone.getNewCurrent()), 3);
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("head SculkSensorBlock/activate(Entity, Level, BlockPos, BlockState, int, int)", """
                // CraftBukkit start
                org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), state.getValue(SculkSensorBlock.POWER), power);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                if (eventRedstone.getNewCurrent() <= 0) {
                    return;
                }
                power = eventRedstone.getNewCurrent();
                // CraftBukkit end
        """);
        source.insert("before SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/if", """
                // CraftBukkit start - Delegate to getExpDrop
            }

            @Override
            public int getExpDrop(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
        """);
        source.replace("SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)/call of", """
                    return this.tryDropExperience(level, pos, stack, ConstantInt.of(5));
        """);
        source.replace("tail SculkSensorBlock/spawnAfterBreak(BlockState, ServerLevel, BlockPos, ItemStack, boolean)", "tail SculkSensorBlock", """

                return 0;
                // CraftBukkit end
             }
        """);
    }
}
