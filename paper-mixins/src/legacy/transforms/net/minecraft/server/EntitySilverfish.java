package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySilverfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.9.4 {
        source.replace("after EntitySilverfish/cG()/call cG", "after EntitySilverfish/cG()/call b", """
                    EntityHuman entityhuman = this.world.findNearbyPlayerNotInCreativeMode(this, 5.0D, EntityHuman.affectsSpawningFilter()); // Paper - affectsSpawning filter
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call i",
        //?} else {
        /*source.insert("after EntitySilverfish/PathfinderGoalSilverfishHideInBlock/c()/call d",
        *///?}
            """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition.getX(), blockposition.getY(), blockposition.getZ(), Blocks.MONSTER_EGG, Block.getId(BlockMonsterEggs.getById(iblockdata.getBlock().toLegacyData(iblockdata)))).isCancelled()) {
                                return;
                            }
                            // CraftBukkit end
        """);
        source.insert("after EntitySilverfish/PathfinderGoalSilverfishWakeOthers/e()/equal_to", """
                                        // CraftBukkit start
                                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockposition1.getX(), blockposition1.getY(), blockposition1.getZ(), Blocks.AIR, 0).isCancelled()) {
                                            continue;
                                        }
                                        // CraftBukkit end
        """);
    }
}
