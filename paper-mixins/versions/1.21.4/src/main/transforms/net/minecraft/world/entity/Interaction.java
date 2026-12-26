package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Interaction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Interaction/skipAttackInteraction(Entity)/assignment", """
                    // CraftBukkit start
                    DamageSource source = player.damageSources().playerAttack(player);
                    org.bukkit.event.entity.EntityDamageEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callNonLivingEntityDamageEvent(this, source, 1.0F, false);
                    if (event.isCancelled()) {
                        return true;
                    }
                    // CraftBukkit end
        """);
        source.replace("Interaction/skipAttackInteraction(Entity)/call generic", """
                        CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(serverPlayer, this, player.damageSources().generic(), 1.0F, (float) event.getFinalDamage(), false); // CraftBukkit // Paper - use correct source and fix taken/dealt param order
        """);
    }
}
