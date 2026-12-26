package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityRabbit/<init>(World)/call c", """
                this.initializePathFinderGoals(); // CraftBukkit - moved code
            }

            // CraftBukkit start - code from constructor
            public void initializePathFinderGoals(){
        """);
        source.insert("after EntityRabbit/<init>(World)", """
            // CraftBukkit end
        """);
        source.insert("after EntityRabbit/PathfinderGoalEatCarrots/e()/equal_to", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.c, blockposition, Blocks.AIR, 0).isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.insert("before EntityRabbit/PathfinderGoalEatCarrots/e()/minus", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(
                                        this.c,
                                        blockposition,
                                        block, block.toLegacyData(iblockdata.set(BlockCarrots.AGE, Integer.valueOf(integer.intValue() - 1)))
                                ).isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
        """);
    }
}
