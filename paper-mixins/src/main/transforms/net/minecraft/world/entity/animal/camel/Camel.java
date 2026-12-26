package io.papermc.paper.transforms.net.minecraft.world.entity.animal.camel;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Camel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("Camel/handleEating(Player, ItemStack)/call heal", """
                        this.heal(2.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        } else {
            source.replace("Camel/handleEating(Player, ItemStack)/call healNaturally", """
                        this.healNaturally(2.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper - Add missing regain reason
            """);
        }
        source.replace("Camel/handleEating(Player, ItemStack)/call setInLove", """
                    this.setInLove(player, itemStack.copy()); // Paper - Fix EntityBreedEvent copying
        """);
        source.replace("Camel/actuallyHurt(ServerLevel, DamageSource, float)/dmg", """
            // CraftBukkit start - void -> boolean
            public boolean actuallyHurt(final ServerLevel level, final DamageSource source, final float dmg, final org.bukkit.event.entity.EntityDamageEvent event) {
                boolean damageResult = super.actuallyHurt(level, source, dmg, event);
                if (!damageResult) return false;
                // CraftBukkit end
        """);
        source.replace("Camel/actuallyHurt(ServerLevel, DamageSource, float)/call actuallyHurt", "        return true; // CraftBukkit\n");
        source.replace("Camel/sitDown()/call isCamelSitting", """
                if (!this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), true).callEvent()) { // Paper - Add EntityToggleSitEvent
        """);
        source.replace("Camel/standUp()/call isCamelSitting", """
                if (this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) { // Paper - Add EntityToggleSitEvent
        """);
        source.insert("before Camel/standUpInstantly()/call setPose", """
                if (this.isCamelSitting() && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) return; // Paper - Add EntityToggleSitEvent
        """);
    }
}
