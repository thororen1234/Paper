package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EatBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EatBlockGoal/canUse()/if", """
                // Paper start - Fix MC-210802
                if (!((net.minecraft.server.level.ServerLevel) this.level).chunkSource.chunkMap.anyPlayerCloseEnoughForSpawning(this.mob.chunkPosition())) {
                    return false;
                }
                // Paper end
        """);
        source.replace("before EatBlockGoal/tick()/call test", "before EatBlockGoal/tick()/boolean_literal", """
                    final BlockState blockState = this.level.getBlockState(blockPos); // Paper - fix wrong block state
                    if (IS_TALL_GRASS.test(blockState)) { // Paper - fix wrong block state
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockPos, blockState.getFluidState().createLegacyBlock(), !getServerLevel(this.level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - fix wrong block state
        """);
        source.replace("after EatBlockGoal/tick()/call is", "before EatBlockGoal/tick()/use Block", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockPos1, Blocks.DIRT.defaultBlockState(), !getServerLevel(this.level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - Fix wrong block state
        """);
    }
}
