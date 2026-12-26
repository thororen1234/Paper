package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySkeletonWither implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntitySkeletonWither/die(DamageSource)", "after EntitySkeletonWither/die(DamageSource)/call die", """
                // super.die(damagesource); // CraftBukkit
        """);
        source.insert("after EntitySkeletonWither/die(DamageSource)/if [1/2]", """
                super.die(damagesource); // CraftBukkit - moved from above
        """);
        //? if >= 1.13.2 {
        source.replace("EntitySkeletonWither/B(Entity)/type_cast", """
                        ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.WITHER, 200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        //?}
    }
}
