package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySilverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntitySilverfish/a(GeneratorAccess, boolean)/equal_to", """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call k", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, BlockMonsterEggs.f(iblockdata.getBlock())).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishWakeOthers/e()/instance_of", """
                                        // CraftBukkit start
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1, Blocks.AIR.getBlockData()).isCancelled()) {
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
