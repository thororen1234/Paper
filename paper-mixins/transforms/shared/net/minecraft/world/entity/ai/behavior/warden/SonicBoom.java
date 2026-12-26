package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SonicBoom implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SonicBoom/tick(ServerLevel, Warden, long)/call x", """
                                target.push(normalize.x() * knockbackHorizontal, normalize.y() * knockbackVertical, normalize.z() * knockbackHorizontal, body); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
    }
}
