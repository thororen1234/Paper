package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorFarm implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BehaviorFarm/a(WorldServer, EntityVillager, long)/greater_than", "after BehaviorFarm/a(WorldServer, EntityVillager, long)/int_literal", """
                    entityvillager.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorTarget(this.a))); // CraftBukkit - decompile error
                    entityvillager.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, (new MemoryTarget(new BehaviorTarget(this.a), 0.5F, 1))); // CraftBukkit - decompile error
        """);
        //? if >= 1.15.2 {
        source.replace("after BehaviorFarm/d(WorldServer, EntityVillager, long)/access c", "tail BehaviorFarm/d(WorldServer, EntityVillager, long)/block [3/14]", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityvillager, this.a, Blocks.AIR.getBlockData()).isCancelled()) {
                            worldserver.a(this.a, true, entityvillager);
                        }
                        // CraftBukkit end
        """);
        //?} else {
        /*source.replace("BehaviorFarm/d(WorldServer, EntityVillager, long)/call b", """
                        // CraftBukkit start
                        if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityvillager, this.a, Blocks.AIR.getBlockData()).isCancelled()) {
                            worldserver.b(this.a, true);
                        }
                        // CraftBukkit end
        """);
        *///?}
        source.insert("before BehaviorFarm/d(WorldServer, EntityVillager, long)/access WHEAT_SEEDS", """
                                // CraftBukkit start
                                Block planted = null;
        """);
        source.replace("BehaviorFarm/d(WorldServer, EntityVillager, long)/access WHEAT", """
                                    planted = Blocks.WHEAT;
        """);
        source.replace("after BehaviorFarm/d(WorldServer, EntityVillager, long)/access POTATO", "after BehaviorFarm/d(WorldServer, EntityVillager, long)/access POTATOES", """
                                    planted = Blocks.POTATOES;
        """);
        source.replace("after BehaviorFarm/d(WorldServer, EntityVillager, long)/access CARROT", "after BehaviorFarm/d(WorldServer, EntityVillager, long)/access CARROTS", """
                                    planted = Blocks.CARROTS;
        """);
        source.replace("BehaviorFarm/d(WorldServer, EntityVillager, long)/access BEETROOTS", """
                                    planted = Blocks.BEETROOTS;
        """);
        source.insert("after BehaviorFarm/d(WorldServer, EntityVillager, long)/if [5/9]", """

                                if (planted != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityvillager, this.a, planted.getBlockData()).isCancelled()) {
                                    worldserver.setTypeAndData(this.a, planted.getBlockData(), 3);
                                } else {
                                    flag = false;
                                }
                                // CraftBukkit end
        """);
        source.replace("after BehaviorFarm/d(WorldServer, EntityVillager, long)/plus", "after BehaviorFarm/d(WorldServer, EntityVillager, long)/access LOOK_TARGET", """
                            entityvillager.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, (new MemoryTarget(new BehaviorTarget(this.a), 0.5F, 1))); // CraftBukkit - decompile error
                            entityvillager.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorTarget(this.a))); // CraftBukkit - decompile error
        """);
    }
}
