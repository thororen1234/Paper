package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StopAttackingIfTargetInvalid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head StopAttackingIfTargetInvalid/create(Predicate<LivingEntity>, BiConsumer<E, LivingEntity>, boolean)/block [6/8]", """
                                // Paper start - better track target change reason
                                final EntityTargetEvent.TargetReason reason;
                                if (!entityinsentient.canAttack(entityliving)) {
                                    reason = EntityTargetEvent.TargetReason.TARGET_INVALID;
                                } else if (shouldForgetIfTargetUnreachable && StopAttackingIfTargetInvalid.isTiredOfTryingToReachTarget(entityinsentient, behaviorbuilder_b.tryGet(memoryaccessor1))) {
                                    reason = EntityTargetEvent.TargetReason.FORGOT_TARGET;
                                } else if (!entityliving.isAlive()) {
                                    reason = EntityTargetEvent.TargetReason.TARGET_DIED;
                                } else if (entityliving.level() != entityinsentient.level()) {
                                    reason = EntityTargetEvent.TargetReason.TARGET_OTHER_LEVEL;
                                } else {
                                    reason = EntityTargetEvent.TargetReason.TARGET_INVALID;
                                }
                                // Paper end
        """);
        source.replace("before StopAttackingIfTargetInvalid/create(Predicate<LivingEntity>, BiConsumer<E, LivingEntity>, boolean)/old", "after StopAttackingIfTargetInvalid/create(Predicate<LivingEntity>, BiConsumer<E, LivingEntity>, boolean)/event", """
                                EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(entityinsentient, null, reason); // Paper
        """);
        source.replace("after StopAttackingIfTargetInvalid/create(Predicate<LivingEntity>, BiConsumer<E, LivingEntity>, boolean)/if [2/3]", "after StopAttackingIfTargetInvalid/create(Predicate<LivingEntity>, BiConsumer<E, LivingEntity>, boolean)/assignment", """
                                // if (event.getTarget() == null) { // Paper - this is wrong, you are skipping the forgetCallback
                                //     memoryaccessor.erase();
                                //     return true;
                                // }
                                // entityliving = ((CraftLivingEntity) event.getTarget()).getHandle();
        """);
    }
}
