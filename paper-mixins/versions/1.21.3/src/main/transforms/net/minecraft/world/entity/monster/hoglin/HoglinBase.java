package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoglinBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HoglinBase/throwTarget(LivingEntity, LivingEntity)/use k", """
                    target.push(vec3.x, k, vec3.z, attacker); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
