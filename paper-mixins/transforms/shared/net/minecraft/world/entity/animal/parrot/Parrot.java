package io.papermc.paper.transforms.net.minecraft.world.entity.animal.parrot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Parrot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Parrot/mobInteract(Player, InteractionHand)/call nextInt", """
                        if (this.random.nextInt(10) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit
        """);
        source.replace("Parrot/mobInteract(Player, InteractionHand)/call addEffect", """
                    this.addEffect(new MobEffectInstance(MobEffects.POISON, 900), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // CraftBukkit
        """);
        source.replace("before Parrot/isPushable()/block", "after Parrot/isPushable()/return", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
                return super.isCollidable(ignoreClimbing); // CraftBukkit - collidable API // Paper - Climbing should not bypass cramming gamerule
        """);
        source.insert("before Parrot/hurtServer(ServerLevel, DamageSource, float)/call setOrderedToSit", """
                // CraftBukkit start
                if (!super.hurtServer(level, source, damage)) {
                    return false;
                }
                // CraftBukkit end
        """);
        source.replace("Parrot/hurtServer(ServerLevel, DamageSource, float)/call hurtServer", "        return true; // CraftBukkit\n");
    }
}
