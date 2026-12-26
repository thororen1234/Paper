package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HurtByTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HurtByTargetGoal/start()/call setTarget", """
                this.mob.setTarget(this.mob.getLastHurtByMob(), org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_ENTITY, true); // CraftBukkit - reason
        """);
        source.replace("head HurtByTargetGoal/alertOther(Mob, LivingEntity)", "tail HurtByTargetGoal/alertOther(Mob, LivingEntity)", """
                mob.setTarget(target, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TARGET_ATTACKED_NEARBY_ENTITY, true); // CraftBukkit - reason
        """);
    }
}
