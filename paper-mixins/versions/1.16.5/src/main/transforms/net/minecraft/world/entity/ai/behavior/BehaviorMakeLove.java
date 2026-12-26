package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorMakeLove implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BehaviorMakeLove/b(WorldServer, EntityVillager, EntityVillager)/block [3/3]", """
                    // CraftBukkit start - call EntityBreedEvent
                    entityvillager2.setAgeRaw(-24000);
                    entityvillager2.setPositionRotation(entityvillager.locX(), entityvillager.locY(), entityvillager.locZ(), 0.0F, 0.0F);
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreedEvent(entityvillager2, entityvillager, entityvillager1, null, null, 0).isCancelled()) {
                        return Optional.empty();
                    }
                    // CraftBukkit end
        """);
        source.replace("after BehaviorMakeLove/b(WorldServer, EntityVillager, EntityVillager)/int_literal [2/4]", "before BehaviorMakeLove/b(WorldServer, EntityVillager, EntityVillager)/type_cast", """
                    worldserver.addAllEntities(entityvillager2, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.BREEDING); // CraftBukkit - added SpawnReason
        """);
        source.replace("before BehaviorMakeLove/a(WorldServer, EntityVillager, BlockPosition)/type_cast", "tail BehaviorMakeLove/a(WorldServer, EntityVillager, BlockPosition)", """
                entityvillager.getBehaviorController().setMemory(MemoryModuleType.HOME, globalpos); // CraftBukkit - decompile error
        """);
    }
}
