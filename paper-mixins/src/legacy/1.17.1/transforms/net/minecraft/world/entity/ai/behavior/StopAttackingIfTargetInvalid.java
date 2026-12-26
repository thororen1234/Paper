package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StopAttackingIfTargetInvalid implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.18.2 {
            "after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call canAttack", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isTiredOfTryingToReachTarget",
            //?} else {
            /*"after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call canAttack", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/type_cast",
            *///?}
            """
                    this.clearAttackTarget(entity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID); // Paper
        """);
        source.replace(
            //? if >= 1.18.2 {
            "after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isTiredOfTryingToReachTarget", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isCurrentTargetDeadOrRemoved",
            //?} else {
            /*"after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/type_cast", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isCurrentTargetDeadOrRemoved",
            *///?}
            """
                    this.clearAttackTarget(entity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET); // Paper
        """);
        source.replace("after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isCurrentTargetDeadOrRemoved", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isCurrentTargetInDifferentLevel", """
                    this.clearAttackTarget(entity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_DIED); // Paper
        """);
        source.replace("after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call isCurrentTargetInDifferentLevel", "before StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call test", """
                    this.clearAttackTarget(entity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_OTHER_LEVEL); // Paper
        """);
        source.replace("after StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/call test", "tail StopAttackingIfTargetInvalid/start(ServerLevel, E, long)/block [6/6]", """
                    this.clearAttackTarget(entity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_INVALID); // Paper
        """);
        source.replace("before StopAttackingIfTargetInvalid/clearAttackTarget(E)", "head StopAttackingIfTargetInvalid/clearAttackTarget(E)", """
            protected void clearAttackTarget(E entity, EntityTargetEvent.TargetReason reason) {
        """);
        source.replace("before StopAttackingIfTargetInvalid/clearAttackTarget(E)/old", "after StopAttackingIfTargetInvalid/clearAttackTarget(E)/event", """
                // Paper start - fix this event
                //EntityLiving old = e0.getBehaviorController().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
                EntityTargetEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, null, reason);
        """);
        source.replace("after StopAttackingIfTargetInvalid/clearAttackTarget(E)/if [1/2]", "after StopAttackingIfTargetInvalid/clearAttackTarget(E)/type_cast", """
                // comment out, bad logic - bad
                /*if (event.getTarget() != null) {
                    e0.getBehaviorController().setMemory(MemoryModuleType.ATTACK_TARGET, ((CraftLivingEntity) event.getTarget()).getHandle());
        """);
        source.replace("tail StopAttackingIfTargetInvalid/clearAttackTarget(E)/block [3/3]", "after StopAttackingIfTargetInvalid/clearAttackTarget(E)/if [2/2]", """
                }*/
                // Paper end
        """);
    }
}
