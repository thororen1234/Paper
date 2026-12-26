package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BehaviorMakeLove/a(EntityVillager, EntityVillager)/entityvillager2", """
                // CraftBukkit start - call EntityBreedEvent
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityvillager2, entityvillager, entityvillager1, null, null, 0).isCancelled()) {
                    return Optional.empty();
                }
                // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after BehaviorMakeLove/a(EntityVillager, EntityVillager)/call locX", "before BehaviorMakeLove/a(EntityVillager, EntityVillager)/type_cast",
            //?} else {
            /*"after BehaviorMakeLove/a(EntityVillager, EntityVillager)/float_literal", "before BehaviorMakeLove/a(EntityVillager, EntityVillager)/type_cast",
            *///?}
            """
                    entityvillager.world.addEntity(entityvillager2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("before BehaviorMakeLove/a(WorldServer, EntityVillager, BlockPosition)/type_cast", "tail BehaviorMakeLove/a(WorldServer, EntityVillager, BlockPosition)", """
                entityvillager.getBehaviorController().setMemory(MemoryModuleType.HOME, globalpos); // CraftBukkit - decompile error
        """);
    }
}
