package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.15.2 {
            "before EntityRabbit/<init>(EntityTypes<? extends EntityRabbit>, World)/call i",
            //?} else if >= 1.14.4 {
            /*"before EntityRabbit/<init>(EntityTypes<? extends EntityRabbit>, World)/call d",
            *///?} else {
            /*"before EntityRabbit/<init>(World)/call c",
            *///?}
            """
                this.initializePathFinderGoals(); // CraftBukkit - moved code
            }

            // CraftBukkit start - code from constructor
            public void initializePathFinderGoals(){
        """);
        source.insert(
            //? if >= 1.14.4 {
            "after EntityRabbit/<init>(EntityTypes<? extends EntityRabbit>, World)",
            //?} else {
            /*"after EntityRabbit/<init>(World)",
            *///?}
            """
            // CraftBukkit end
        """);
        //? if >= 1.14.4 {
        source.replace("EntityRabbit/setRabbitType(int)/new PathfinderGoalHurtByTarget", """
                    this.targetSelector.a(1, (new PathfinderGoalHurtByTarget(this, new Class[0])).a(new Class[0])); // CraftBukkit - decompile error
        """);
        //?} else {
        /*source.replace("head EntityRabbit/createChild(EntityAgeable)", "before EntityRabbit/createChild(EntityAgeable)/i", """
                EntityRabbit entityrabbit = EntityTypes.RABBIT.create(world); // Paper
        """);
        *///?}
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
