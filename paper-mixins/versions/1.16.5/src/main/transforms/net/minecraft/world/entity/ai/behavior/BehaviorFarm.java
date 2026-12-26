package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorFarm implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BehaviorFarm/a(WorldServer, EntityVillager, long)/greater_than", "after BehaviorFarm/a(WorldServer, EntityVillager, long)/int_literal", """
                    entityvillager.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorTarget(this.farmBlock))); // CraftBukkit - decompile error
                    entityvillager.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, (new MemoryTarget(new BehaviorTarget(this.farmBlock), 0.5F, 1))); // CraftBukkit - decompile error
        """);
        source.replace("head BehaviorFarm/d(WorldServer, EntityVillager, long)/block [4/15]", "tail BehaviorFarm/d(WorldServer, EntityVillager, long)/block [4/15]", """
                            // CraftBukkit start
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityvillager, this.farmBlock, Blocks.AIR.getBlockData()).isCancelled()) {
                                worldserver.a(this.farmBlock, true, entityvillager);
                            }
                            // CraftBukkit end
        """);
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
        source.insert("after BehaviorFarm/d(WorldServer, EntityVillager, long)/if [6/10]", """

                                    if (planted != null && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entityvillager, this.farmBlock, planted.getBlockData()).isCancelled()) {
                                        worldserver.setTypeAndData(this.farmBlock, planted.getBlockData(), 3);
                                    } else {
                                        flag = false;
                                    }
                                    // CraftBukkit end
        """);
        source.replace("after BehaviorFarm/d(WorldServer, EntityVillager, long)/plus", "after BehaviorFarm/d(WorldServer, EntityVillager, long)/access LOOK_TARGET", """
                                entityvillager.getBehaviorController().setMemory(MemoryModuleType.WALK_TARGET, (new MemoryTarget(new BehaviorTarget(this.farmBlock), 0.5F, 1))); // CraftBukkit - decompile error
                                entityvillager.getBehaviorController().setMemory(MemoryModuleType.LOOK_TARGET, (new BehaviorTarget(this.farmBlock))); // CraftBukkit - decompile error
        """);
    }
}
