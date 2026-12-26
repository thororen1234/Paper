package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Silverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Silverfish/checkSilverfishSpawnRules(EntityType<Silverfish>, LevelAccessor, MobSpawnType, BlockPos, RandomSource)/equal_to", """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
        source.replace("before Silverfish/SilverfishWakeUpFriendsGoal/tick()/call isCancelled", "before Silverfish/SilverfishWakeUpFriendsGoal/tick()/continue", """
                                        // Paper start
                                        BlockState afterState = world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : ((InfestedBlock) block).hostStateByInfested(world.getBlockState(blockposition1));
                                        org.bukkit.event.entity.EntityChangeBlockEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1, afterState);
                                        if (event.isCancelled()) {
                                        // Paper end
        """);
    }
}
