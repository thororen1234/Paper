package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Silverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Silverfish/checkSilverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, EntitySpawnReason, BlockPos, RandomSource)/equal_to", """
                    return !(nearestPlayer != null && !nearestPlayer.affectsSpawning) && nearestPlayer == null; // Paper - Affects Spawning API
        """);
        source.insert("before Silverfish/SilverfishMergeWithStoneGoal/start()/int_literal", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockPos, InfestedBlock.infestedStateByHost(blockState))) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.replace("Silverfish/SilverfishMergeWithStoneGoal/start()/call discard", """
                            this.mob.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.ENTER_BLOCK); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before Silverfish/SilverfishWakeUpFriendsGoal/tick()/use GameRules", """
                                        // CraftBukkit start
                                        BlockState afterState = getServerLevel(level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) ? blockState.getFluidState().createLegacyBlock() : ((InfestedBlock) block).hostStateByInfested(level.getBlockState(blockPos1)); // Paper - fix wrong block state
                                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockPos1, afterState)) { // Paper - fix wrong block state
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
