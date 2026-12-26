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
        source.replace("head EntityRabbit/createChild(EntityAgeable)", "before EntityRabbit/createChild(EntityAgeable)/i", """
                EntityRabbit entityrabbit = EntityTypes.RABBIT.create(world); // Paper
        """);
        source.insert("after EntityRabbit/PathfinderGoalEatCarrots/e()/equal_to", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.entity, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.insert("before EntityRabbit/PathfinderGoalEatCarrots/e()/minus", """
                                // CraftBukkit start
                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(
                                        this.entity,
                                        blockposition,
                                        iblockdata.set(BlockCarrots.AGE, integer - 1)
                                ).isCancelled()) {
                                    return;
                                }
                                // CraftBukkit end
        """);
    }
}
