package io.papermc.paper.transforms.net.minecraft.world.entity.animal.camel;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Camel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Camel/handleEating(Player, ItemStack)/call heal", """
                        this.heal(2.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
        """);
        source.replace("Camel/handleEating(Player, ItemStack)/call setInLove", """
                        this.setInLove(player, item.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("head Camel/actuallyHurt(DamageSource, float)", "before Camel/actuallyHurt(DamageSource, float)/expression_statement", """
            protected boolean actuallyHurt(DamageSource damagesource, float f) { // Paper - change return type to boolean
        """);
        source.replace("after Camel/actuallyHurt(DamageSource, float)/expression_statement", "tail Camel/actuallyHurt(DamageSource, float)", """
                return super.actuallyHurt(damagesource, f); // Paper - change return type to boolean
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
