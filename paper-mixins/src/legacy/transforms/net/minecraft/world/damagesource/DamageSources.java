package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head DamageSources/explosion(Entity, Entity)", "tail DamageSources/explosion(Entity, Entity, ResourceKey<DamageType>)", """
                return this.source(attacker != null && source != null ? DamageTypes.PLAYER_EXPLOSION : DamageTypes.EXPLOSION, source, attacker); // Paper - revert to vanilla
        """);
    }
}
