package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityParrot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityParrot/bO", "head EntityParrot/block", """
            private static final Map<EntityTypes<?>, SoundEffect> bP = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.replace("before EntityParrot/a(EntityHuman, EnumHand)/call nextInt", "before EntityParrot/a(EntityHuman, EnumHand)/call c", """
                        if (this.random.nextInt(10) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) { // CraftBukkit
        """);
        source.replace("before EntityParrot/a(EntityHuman, EnumHand)/new MobEffect", "before EntityParrot/a(EntityHuman, EnumHand)/call u", """
                    this.addEffect(new MobEffect(MobEffects.POISON, 900), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.replace("after EntityParrot/damageEntity(DamageSource, float)/not_equal_to", "after EntityParrot/damageEntity(DamageSource, float)/call setSitting", """
                        // CraftBukkit - moved into EntityLiving.d(DamageSource, float)
                        // this.goalSit.setSitting(false);
        """);
    }
}
