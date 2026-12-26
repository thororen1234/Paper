package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExplosionDamageCalculator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ExplosionDamageCalculator/getEntityDamageAmount(Explosion, Entity)", """
            @io.papermc.paper.annotation.DoNotUse @Deprecated // Paper
        """);
        source.insert("head ExplosionDamageCalculator/getEntityDamageAmount(Explosion, Entity)", """
                // Paper start - actually optimise explosions
                return this.getEntityDamageAmount(explosion, entity, Explosion.getSeenPercent(explosion.center(), entity));
            }
            public float getEntityDamageAmount(Explosion explosion, Entity entity, double seenPercent) {
                // Paper end - actually optimise explosions
        """);
        source.replace("after ExplosionDamageCalculator/getEntityDamageAmount(Explosion, Entity)/d", "after ExplosionDamageCalculator/getEntityDamageAmount(Explosion, Entity)/e", """
                double e = (1.0 - d) * seenPercent; // Paper - actually optimise explosions
        """);
    }
}
