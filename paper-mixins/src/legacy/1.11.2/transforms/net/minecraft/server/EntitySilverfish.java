package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySilverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.12.2 {
            "after EntitySilverfish/P()/call b", "after EntitySilverfish/P()/equal_to",
            //?} else {
            /*"after EntitySilverfish/cM()/call b", "after EntitySilverfish/cM()/equal_to",
            *///?}
            """
                    return !(entityhuman != null && !entityhuman.affectsSpawning) && entityhuman == null; // Paper - Affects Spawning API
        """);
        source.insert(
            //? if >= 1.12.2 {
            "after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call x",
            //?} else {
            /*"after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call i",
            *///?}
            """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.a, blockposition, Blocks.MONSTER_EGG, Block.getId(BlockMonsterEggs.getById(iblockdata.getBlock().toLegacyData(iblockdata)))).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishWakeOthers/e()/equal_to", """
                                        // CraftBukkit start
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1, Blocks.AIR, 0).isCancelled()) {
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
