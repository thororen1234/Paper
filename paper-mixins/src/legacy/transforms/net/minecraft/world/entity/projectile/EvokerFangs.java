package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EvokerFangs implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.3 {
            "EvokerFangs/dealDamageTo(LivingEntity)/call hurt",
            //?} else {
            /*"after EvokerFangs/dealDamageTo(LivingEntity)/equal_to", "after EvokerFangs/dealDamageTo(LivingEntity)/call magic",
            *///?}
            """
                        target.hurt(this.damageSources().magic().customEventDamager(this), 6.0F); // CraftBukkit // Paper - fix DamageSource API
        """);
    }
}
