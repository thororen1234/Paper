package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Silverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Silverfish/checkSilverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/equal_to", """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
        source.replace("before Silverfish/SilverfishWakeUpFriendsGoal/tick()/logical_complement", "before Silverfish/SilverfishWakeUpFriendsGoal/tick()/continue", """
                                        BlockState afterState = world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) ? iblockdata.getFluidState().createLegacyBlock() : ((InfestedBlock) block).hostStateByInfested(world.getBlockState(blockposition1)); // Paper - fix wrong block state
                                        if (!CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1, afterState)) { // Paper - fix wrong block state
        """);
    }
}
