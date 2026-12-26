package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SetLookAndInteract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head SetLookAndInteract/checkExtraStartConditions(ServerLevel, LivingEntity)/block", "tail SetLookAndInteract/checkExtraStartConditions(ServerLevel, LivingEntity)", """
                // Paper start - remove streams
                if (!this.selfFilter.test(entity)) {
                    return false;
                }

                List<LivingEntity> visibleEntities = this.getVisibleEntities(entity);
                for (int i = 0; i < visibleEntities.size(); i++) {
                    LivingEntity livingEntity = visibleEntities.get(i);
                    if (this.isMatchingTarget(livingEntity)) {
                        return true;
                    }
                }
                return false;
                // Paper end - remove streams
        """);
        source.replace("after SetLookAndInteract/start(ServerLevel, LivingEntity, long)/brain", "tail SetLookAndInteract/start(ServerLevel, LivingEntity, long)", """
                // Paper start - remove streams
                List<LivingEntity> list = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).orElse(null);
                if (list != null) {
                    double maxRangeSquared = (double)this.interactionRangeSqr;
                    for (int i = 0; i < list.size(); i++) {
                        LivingEntity livingEntity2 = list.get(i);
                        if (livingEntity2.distanceToSqr(entity) <= maxRangeSquared) {
                            if (this.isMatchingTarget(livingEntity2)) {
                                brain.setMemory(MemoryModuleType.INTERACTION_TARGET, livingEntity2);
                                brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(livingEntity2, true));
                                break;
                            }
                        }
                    }
                }
                // Paper end - remove streams
        """);
    }
}
