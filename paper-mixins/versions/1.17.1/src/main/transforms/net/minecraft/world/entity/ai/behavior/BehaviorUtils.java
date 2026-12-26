package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BehaviorUtils implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/parenthesized", "after BehaviorUtils/getLivingEntityFromUUIDMemory(LivingEntity, MemoryModuleType<UUID>)/instance_of", """
                }).map((entity2) -> { // Paper - remap fix
                    return entity2 instanceof LivingEntity ? (LivingEntity) entity2 : null; // Paper - remap fix
        """);
    }
}
