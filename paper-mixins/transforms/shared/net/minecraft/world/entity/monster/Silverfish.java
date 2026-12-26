package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Silverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Silverfish/checkSilverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/call getX", """
                Player nearestPlayer = level.getNearestPlayerThatAffectsSpawning(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5.0, true); // Paper - Affects Spawning API
        """);
        source.insert("before Silverfish/SilverfishMergeWithStoneGoal/start()/call setBlockAndUpdate", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, pos, InfestedBlock.infestedStateByHost(blockState))) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("Silverfish/SilverfishMergeWithStoneGoal/start()/call discard", """
                            this.mob.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.ENTER_BLOCK); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Silverfish/SilverfishWakeUpFriendsGoal/tick()/call get", """
                                        // CraftBukkit start
                                        BlockState afterState = getServerLevel(level).getGameRules().get(GameRules.MOB_GRIEFING) ? blockState.getFluidState().createLegacyBlock() : infestedBlock.hostStateByInfested(level.getBlockState(testPos)); // Paper - fix wrong block state
                                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, testPos, afterState)) { // Paper - fix wrong block state
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
