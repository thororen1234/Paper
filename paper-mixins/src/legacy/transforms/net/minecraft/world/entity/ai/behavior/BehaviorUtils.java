package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/use uuid", "before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/entityliving1",
            //?} else {
            /*"after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/type_cast", "before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/entityliving1",
            *///?}
            """
                }).map((entity1) -> { // Paper - remap fix
        """);
        source.replace("before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/if", "after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/instance_of", """
                    if (entity1 instanceof LivingEntity entityliving2) { // Paper - remap fix
        """);
    }
}
