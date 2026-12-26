package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalVillagerFarm implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after PathfinderGoalVillagerFarm/e()/call w", "after PathfinderGoalVillagerFarm/e()/call setAir", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.f, blockposition, Blocks.AIR.getBlockData()).isCancelled()) {
                            world.setAir(blockposition, true);
                        }
                        // CraftBukkit end
        """);
        source.insert("after PathfinderGoalVillagerFarm/e()/logical_complement", """
                                // CraftBukkit start
                                Block planted = null;
        """);
        source.replace("PathfinderGoalVillagerFarm/e()/access WHEAT", """
                                    planted = Blocks.WHEAT;
        """);
        source.replace("after PathfinderGoalVillagerFarm/e()/access POTATO", "after PathfinderGoalVillagerFarm/e()/access POTATOES", """
                                    planted = Blocks.POTATOES;
        """);
        source.replace("after PathfinderGoalVillagerFarm/e()/access CARROT", "after PathfinderGoalVillagerFarm/e()/access CARROTS", """
                                    planted = Blocks.CARROTS;
        """);
        source.replace("PathfinderGoalVillagerFarm/e()/access BEETROOTS", """
                                    planted = Blocks.BEETROOTS;
        """);
        source.insert("after PathfinderGoalVillagerFarm/e()/if [4/6]", """

                                if (planted != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this.f, blockposition, planted.getBlockData()).isCancelled()) {
                                    world.setTypeAndData(blockposition, planted.getBlockData(), 3);
                                } else {
                                    flag = false;
                                }
                                // CraftBukkit end
        """);
    }
}
