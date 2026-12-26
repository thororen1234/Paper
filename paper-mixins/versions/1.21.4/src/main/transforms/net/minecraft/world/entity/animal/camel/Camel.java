package io.papermc.paper.transforms.net.minecraft.world.entity.animal.camel;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Camel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Camel/handleEating(Player, ItemStack)/call heal", """
                        this.heal(2.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
        """);
        source.replace("Camel/handleEating(Player, ItemStack)/use player", """
                        this.setInLove(player, stack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("head Camel/actuallyHurt(ServerLevel, DamageSource, float)", "after Camel/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(ServerLevel level, DamageSource damageSource, float amount, org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
                if (!damageResult) return false;
                // CraftBukkit end
        """);
        source.replace("before Camel/actuallyHurt(ServerLevel, DamageSource, float)/use level", "tail Camel/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true; // CraftBukkit
        """);
        source.replace("head Camel/sitDown()", "after Camel/sitDown()/parenthesized", """
                if (!this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), true).callEvent()) { // Paper - Add EntityToggleSitEvent
        """);
        source.replace("head Camel/standUp()", "after Camel/standUp()/parenthesized", """
                if (this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) { // Paper - Add EntityToggleSitEvent
        """);
        source.insert("head Camel/standUpInstantly()", """
                if (this.isCamelSitting() && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) return; // Paper - Add EntityToggleSitEvent
        """);
    }
}
