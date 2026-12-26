package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.20.4 {
            "after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/call level", "before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/entityliving1",
            //?} else {
            /*"after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/call getEntity", "before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/entityliving1",
            *///?}
            """
                }).map((entity1) -> { // Paper - remap fix
        """);
        source.replace("before BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/if", "after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/entityliving2", """
                    if (entity1 instanceof LivingEntity) { // Paper - remap fix
                        LivingEntity entityliving2 = (LivingEntity) entity1; // Paper - remap fix
        """);
    }
}
