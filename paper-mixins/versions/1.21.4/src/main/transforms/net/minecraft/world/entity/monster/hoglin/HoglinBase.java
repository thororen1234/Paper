package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoglinBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HoglinBase/throwTarget(LivingEntity, LivingEntity)/use d4", """
                    target.push(vec3.x, d4, vec3.z, hoglin); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
