package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalEatTile implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access predicate", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        // CraftBukkit end
        """);
        source.replace("after PathfinderGoalEatTile/e()/call test", "before PathfinderGoalEatTile/e()/call b", """
                        // CraftBukkit
                        if (!CraftEventFactory.callEntityChangeBlockEvent(this.b, blockposition, Blocks.AIR.getBlockData(), !this.c.getGameRules().getBoolean(GameRules.MOB_GRIEFING)).isCancelled()) {
        """);
        source.replace("after PathfinderGoalEatTile/e()/call a", "before PathfinderGoalEatTile/e()/call triggerEffect", """
                            // CraftBukkit
                            if (!CraftEventFactory.callEntityChangeBlockEvent(this.b, blockposition, Blocks.AIR.getBlockData(), !this.c.getGameRules().getBoolean(GameRules.MOB_GRIEFING)).isCancelled()) {
        """);
    }
}
