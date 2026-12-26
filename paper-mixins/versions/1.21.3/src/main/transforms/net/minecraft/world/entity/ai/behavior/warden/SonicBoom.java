package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SonicBoom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SonicBoom/tick(ServerLevel, Warden, long)/use d", """
                                target.push(vec33.x() * e, vec33.y() * d, vec33.z() * e, entity); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
