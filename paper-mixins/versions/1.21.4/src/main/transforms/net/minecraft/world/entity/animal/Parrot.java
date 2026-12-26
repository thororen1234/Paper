package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Parrot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Parrot/mobInteract(Player, InteractionHand)/equal_to", """
                        if (this.random.nextInt(10) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit
        """);
        source.replace("Parrot/mobInteract(Player, InteractionHand)/access POISON", """
                    this.addEffect(new MobEffectInstance(MobEffects.POISON, 900), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.replace("head Parrot/isPushable()", "tail Parrot/isPushable()", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
                return super.isCollidable(ignoreClimbing); // CraftBukkit - collidable API // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before Parrot/hurtServer(ServerLevel, DamageSource, float)/call setOrderedToSit", """
                    // CraftBukkit start
                    if (!super.hurtServer(level, damageSource, amount)) {
                        return false;
                    }
        """);
        source.replace("Parrot/hurtServer(ServerLevel, DamageSource, float)/use super", """
                    return true;
                    // CraftBukkit
        """);
    }
}
