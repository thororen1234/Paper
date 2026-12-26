package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RamTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RamTarget/tick(ServerLevel, Goat, long)/h", "after RamTarget/tick(ServerLevel, Goat, long)/call x", """
                    livingEntity.knockback(h * g * this.getKnockbackForce.applyAsDouble(entity), this.ramDirection.x(), this.ramDirection.z(), entity, org.bukkit.event.entity.EntityKnockbackEvent.KnockbackCause.ENTITY_ATTACK); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
