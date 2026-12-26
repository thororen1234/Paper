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
        source.replace("before EatBlockGoal/tick()/call test", "before EatBlockGoal/tick()/boolean_literal",
        //? if >= 1.21.3 {
            """
                    final BlockState blockState = this.level.getBlockState(blockposition); // Paper - fix wrong block state
                    if (EatBlockGoal.IS_TALL_GRASS.test(blockState)) { // Paper - fix wrong block state
                        if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockposition, blockState.getFluidState().createLegacyBlock(), !getServerLevel(this.level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - fix wrong block state
        """);
        source.replace("after EatBlockGoal/tick()/call is", "before EatBlockGoal/tick()/use Block", """
                            if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockposition1, Blocks.DIRT.defaultBlockState(), !getServerLevel(this.level).getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - Fix wrong block state
        """);
        //?} else {
        /*    """
                    final BlockState blockState = this.level.getBlockState(blockposition); // Paper - fix wrong block state
                    if (EatBlockGoal.IS_TALL_GRASS.test(blockState)) { // Paper - fix wrong block state
                        if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockposition, blockState.getFluidState().createLegacyBlock(), !this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - fix wrong block state
        """);
        source.replace("after EatBlockGoal/tick()/call is", "before EatBlockGoal/tick()/call getId", """
                            if (CraftEventFactory.callEntityChangeBlockEvent(this.mob, blockposition1, Blocks.DIRT.defaultBlockState(), !this.level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING))) { // CraftBukkit // Paper - Fix wrong block state
        """);
        *///?}
    }
}
