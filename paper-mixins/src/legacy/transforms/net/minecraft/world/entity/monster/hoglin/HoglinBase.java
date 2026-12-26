package io.papermc.paper.transforms.net.minecraft.world.entity.monster.hoglin;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoglinBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after HoglinBase/throwTarget(LivingEntity, LivingEntity)/k", "after HoglinBase/throwTarget(LivingEntity, LivingEntity)/call push",
        //? if >= 1.20.4 {
            """
                    target.push(vec3.x, k, vec3.z, attacker); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        //?} else {
        /*    """
                    target.push(vec3.x, k, vec3.z, attacker); // Paper
        """);
        *///?}
    }
}
