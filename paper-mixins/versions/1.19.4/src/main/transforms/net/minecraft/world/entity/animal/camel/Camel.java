package io.papermc.paper.transforms.net.minecraft.world.entity.animal.camel;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Camel implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Camel/customServerAiStep()/brain", """
                Brain<Camel> brain = (Brain<Camel>) this.getBrain(); // Paper - decompile fix
        """);
        source.replace("Camel/handleEating(Player, ItemStack)/call heal", """
                        this.heal(2.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // Paper
        """);
        source.replace("head Camel/actuallyHurt(DamageSource, float)", "head Camel/actuallyHurt(DamageSource, float)/block", """
            protected boolean damageEntity0(DamageSource source, float amount) { // Paper - fix CB method rename issue
        """);
        source.replace("after Camel/actuallyHurt(DamageSource, float)/call standUpPanic", "tail Camel/actuallyHurt(DamageSource, float)", """
                return super.damageEntity0(source, amount); // Paper - fix CB method rename issue
        """);
        source.replace("head Camel/sitDown()", "after Camel/sitDown()/parenthesized", """
                if (!this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), true).callEvent()) { // Paper
        """);
        source.replace("head Camel/standUp()", "after Camel/standUp()/parenthesized", """
                if (this.isCamelSitting() && new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) { // Paper
        """);
        source.insert("head Camel/standUpPanic()", """
                if (this.isCamelSitting() && !new io.papermc.paper.event.entity.EntityToggleSitEvent(this.getBukkitEntity(), false).callEvent()) return; // Paper
        """);
    }
}
