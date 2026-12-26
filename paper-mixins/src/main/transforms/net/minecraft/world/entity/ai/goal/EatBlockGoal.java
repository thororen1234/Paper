package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EatBlockGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EatBlockGoal/tick()/call test", "before EatBlockGoal/tick()/call destroyBlock", """
                    final BlockState blockState = this.level.getBlockState(pos); // Paper - fix wrong block state
                    if (IS_EDIBLE.test(blockState)) { // Paper - fix wrong block state
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, pos, blockState.getFluidState().createLegacyBlock(), !getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING))) { // CraftBukkit // Paper - fix wrong block state
        """);
        source.replace("EatBlockGoal/tick()/call get [2/2]", """
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.mob, below, Blocks.DIRT.defaultBlockState(), !getServerLevel(this.level).getGameRules().get(GameRules.MOB_GRIEFING))) { // CraftBukkit // Paper - Fix wrong block state
        """);
    }
}
