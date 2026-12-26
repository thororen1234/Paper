package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal.target;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NearestAttackableTargetGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("NearestAttackableTargetGoal/start()/call setTarget", """
                this.mob.setTarget(this.target, this.target instanceof ServerPlayer ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY); // CraftBukkit - reason
        """);
    }
}
