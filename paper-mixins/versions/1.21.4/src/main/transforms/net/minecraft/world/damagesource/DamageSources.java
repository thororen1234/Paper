package io.papermc.paper.transforms.net.minecraft.world.damagesource;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DamageSources implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DamageSources/genericKill", """
            // CraftBukkit start
            private final DamageSource melting;
            private final DamageSource poison;
        """);
        source.insert("before DamageSources/<init>(RegistryAccess)/access inFire", """
                this.melting = this.source(DamageTypes.ON_FIRE).melting();
                this.poison = this.source(DamageTypes.MAGIC).poison();
                // CraftBukkit end
        """);
        source.insert("before DamageSources/inFire()", """
            // CraftBukkit start
            public DamageSource melting() {
                return this.melting;
            }

            public DamageSource poison() {
                return this.poison;
            }
            // CraftBukkit end

        """);
        source.replace("head DamageSources/badRespawnPointExplosion(Vec3)", "tail DamageSources/badRespawnPointExplosion(Vec3)", """
                // CraftBukkit start
                return this.badRespawnPointExplosion(position, null);
            }

            public DamageSource badRespawnPointExplosion(Vec3 position, org.bukkit.block.BlockState blockState) {
                return new DamageSource(this.damageTypes.getOrThrow(DamageTypes.BAD_RESPAWN_POINT), position).directBlockState(blockState);
                // CraftBukkit end
        """);
    }
}
