package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalVillagerFarm implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.12.2 {
            "after PathfinderGoalVillagerFarm/e()/call z", "after PathfinderGoalVillagerFarm/e()/call setAir",
            //?} else if >= 1.11.2 {
            /*"after PathfinderGoalVillagerFarm/e()/call A", "after PathfinderGoalVillagerFarm/e()/call setAir",
            *///?} else {
            /*"after PathfinderGoalVillagerFarm/e()/call y", "after PathfinderGoalVillagerFarm/e()/call setAir",
            *///?}
            """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.c, blockposition, Blocks.AIR, 0).isCancelled()) {
                            world.setAir(blockposition, true);
                        }
                        // CraftBukkit end
        """);
        //? if >= 1.11.2 {
        source.insert("after PathfinderGoalVillagerFarm/e()/logical_complement", """
                                // CraftBukkit start
                                Block planted = null;
        """);
        //?} else {
        /*source.insert("after PathfinderGoalVillagerFarm/e()/not_equal_to", """
                                // CraftBukkit start
                                Block planted = null;

        """);
        *///?}
        source.replace("PathfinderGoalVillagerFarm/e()/access WHEAT", """
                                    planted = Blocks.WHEAT;
        """);
        source.replace("after PathfinderGoalVillagerFarm/e()/access POTATO", "after PathfinderGoalVillagerFarm/e()/access POTATOES", """
                                    planted = Blocks.POTATOES;
        """);
        source.replace("after PathfinderGoalVillagerFarm/e()/access CARROT", "after PathfinderGoalVillagerFarm/e()/access CARROTS", """
                                    planted = Blocks.CARROTS;
        """);
        source.replace("PathfinderGoalVillagerFarm/e()/access BEETROOT", """
                                    planted = Blocks.BEETROOT;
        """);
        source.insert("after PathfinderGoalVillagerFarm/e()/if [4/6]", """

                                if (planted != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.c, blockposition, planted, 0).isCancelled()) {
                                    world.setTypeAndData(blockposition, planted.getBlockData(), 3);
                                } else {
                                    flag = false;
                                }
                                // CraftBukkit end
        """);
    }
}
