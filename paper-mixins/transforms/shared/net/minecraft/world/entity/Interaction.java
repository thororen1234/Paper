package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Interaction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Interaction/skipAttackInteraction(Entity)/call level", """
                    // CraftBukkit start
                    DamageSource damageSource = player.damageSources().generic().eventEntityDamager(source);
                    org.bukkit.event.entity.EntityDamageEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNonLivingEntityDamageEvent(this, damageSource, 1.0F, false);
                    if (event.isCancelled()) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("Interaction/skipAttackInteraction(Entity)/call trigger", """
                        CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, damageSource, 1.0F, (float) event.getFinalDamage(), false); // CraftBukkit
        """);
    }
}
