package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TurtleEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TurtleEggBlock/destroyEgg(Level, BlockState, BlockPos, Entity, int)/call decreaseEggs", """
                    // CraftBukkit start - Step on eggs
                    org.bukkit.event.Cancellable cancellable;
                    if (entity instanceof Player) {
                        cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((Player) entity, org.bukkit.event.block.Action.PHYSICAL, pos, null, null, null);
                    } else {
                        cancellable = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos));
                        level.getCraftServer().getPluginManager().callEvent((org.bukkit.event.entity.EntityInteractEvent) cancellable);
                    }

                    if (cancellable.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before TurtleEggBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/access TURTLE_EGG_CRACK", """
                        // CraftBukkit start - Call BlockGrowEvent
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(HATCH, hatch + 1), Block.UPDATE_CLIENTS)) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("TurtleEggBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call setBlock", "");
        source.insert("before TurtleEggBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/access TURTLE_EGG_HATCH", """
                        // CraftBukkit start - Call BlockFadeEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("TurtleEggBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/call addFreshEntity", """
                                level.addFreshEntity(turtle, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EGG); // CraftBukkit
        """);
        source.insert("before TurtleEggBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/block", """
                , boolean includeDrops, boolean dropExp // Paper - fix drops not preventing stats/food exhaustion
        """);
        source.replace("TurtleEggBlock/playerDestroy(ServerLevel, ServerPlayer, BlockPos, BlockState, BlockEntity, ItemStack)/call playerDestroy", """
                super.playerDestroy(level, player, pos, state, blockEntity, destroyedWith, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
    }
}
