package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StopAttackingIfTargetInvalid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StopAttackingIfTargetInvalid/create(StopAttackingIfTargetInvalid.StopAttackCondition, StopAttackingIfTargetInvalid.TargetErasedCallback<E>, boolean)/call accept", """
                                // Paper start - better track target change reason
                                final org.bukkit.event.entity.EntityTargetEvent.TargetReason reason;
                                if (!body.canAttack(target)) {
                                    reason = org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID;
                                } else if (canGrowTiredOfTryingToReachTarget && StopAttackingIfTargetInvalid.isTiredOfTryingToReachTarget(body, i.tryGet(cantReachSince))) {
                                    reason = org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET;
                                } else if (!target.isAlive()) {
                                    reason = org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_DIED;
                                } else if (target.level() != body.level()) {
                                    reason = org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_OTHER_LEVEL;
                                } else {
                                    reason = org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID;
                                }
                                // Paper end
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityTargetEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(body, null, reason); // Paper
                                if (event.isCancelled()) {
                                    return false;
                                }
                                if (event.getTarget() != null) {
                                    body.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle());
                                    return true;
                                }
                                // CraftBukkit end
        """);
    }
}
