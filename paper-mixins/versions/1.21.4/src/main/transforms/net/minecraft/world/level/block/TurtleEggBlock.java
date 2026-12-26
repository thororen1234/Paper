package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TurtleEggBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TurtleEggBlock/destroyEgg(Level, BlockState, BlockPos, Entity, int)/use pos", """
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
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockGrowEvent(level, pos, state.setValue(TurtleEggBlock.HATCH, hatchValue + 1), 2)) {
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("TurtleEggBlock/randomTick(BlockState, ServerLevel, BlockPos, RandomSource)/use Integer", """
                        // level.setBlock(pos, state.setValue(HATCH, Integer.valueOf(hatchValue + 1)), 2); // CraftBukkit - handled above
        """);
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
        source.replace("head TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)", "after TurtleEggBlock/playerDestroy(Level, Player, BlockPos, BlockState, BlockEntity, ItemStack)/use te", """
            public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity te, ItemStack stack, boolean includeDrops, boolean dropExp) { // Paper - fix drops not preventing stats/food exhaustion
                super.playerDestroy(level, player, pos, state, te, stack, includeDrops, dropExp); // Paper - fix drops not preventing stats/food exhaustion
        """);
    }
}
