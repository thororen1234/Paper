package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityParrot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityParrot/bx", "head EntityParrot/block", """
            private static final Map<EntityTypes<?>, SoundEffect> by = (Map) SystemUtils.a(Maps.newHashMap(), (hashmap) -> { // CraftBukkit - decompile error
        """);
        source.replace("before EntityParrot/b(EntityHuman, EnumHand)/call nextInt", "before EntityParrot/b(EntityHuman, EnumHand)/call tame", """
                        if (this.random.nextInt(10) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, entityhuman).isCancelled()) { // CraftBukkit
        """);
        source.replace("EntityParrot/b(EntityHuman, EnumHand)/new MobEffect", """
                    this.addEffect(new MobEffect(MobEffects.POISON, 900), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.replace("head EntityParrot/isCollidable()", "tail EntityParrot/isCollidable()", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper
                return super.isCollidable(ignoreClimbing); // CraftBukkit - collidable API // Paper
        """);
        source.replace("EntityParrot/damageEntity(DamageSource, float)/call setWillSit", """
                    // this.setWillSit(false); // CraftBukkit - moved into EntityLiving.damageEntity(DamageSource, float)
        """);
    }
}
