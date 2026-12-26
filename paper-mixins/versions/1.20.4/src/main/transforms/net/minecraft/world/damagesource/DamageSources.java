package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DamageSources/badRespawnPointExplosion(Vec3)", """
            @Deprecated @io.papermc.paper.annotation.DoNotUse // Paper - add exploded state
        """);
        source.replace("head DamageSources/badRespawnPointExplosion(Vec3)", "tail DamageSources/badRespawnPointExplosion(Vec3)", """
                // Paper start - add exploded state
                return this.badRespawnPointExplosion(position, null);
            }

            public DamageSource badRespawnPointExplosion(Vec3 position, @Nullable org.bukkit.block.BlockState explodedBlockState) {
                DamageSource source = new DamageSource(this.damageTypes.getHolderOrThrow(DamageTypes.BAD_RESPAWN_POINT), position);
                source.explodedBlockState = explodedBlockState;
                return source;
                // Paper end - add exploded state
        """);
    }
}
