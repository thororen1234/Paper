package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RamTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after RamTarget/tick(ServerLevel, E, long)/h", "after RamTarget/tick(ServerLevel, E, long)/call x", """
                    livingEntity.knockback((double)(h * g) * this.getKnockbackForce.applyAsDouble(pathfinderMob), this.ramDirection.x(), this.ramDirection.z(), pathfinderMob); // Paper
        """);
    }
}
