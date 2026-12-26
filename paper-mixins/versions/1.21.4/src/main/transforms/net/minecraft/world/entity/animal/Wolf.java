package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Wolf implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Wolf/hurtServer(ServerLevel, DamageSource, float)/call setOrderedToSit", """
                    if (!super.hurtServer(level, damageSource, amount)) return false; // CraftBukkit
        """);
        source.replace("Wolf/hurtServer(ServerLevel, DamageSource, float)/use super", """
                    return true; // CraftBukkit
        """);
        source.replace("head Wolf/actuallyHurt(ServerLevel, DamageSource, float)", "after Wolf/actuallyHurt(ServerLevel, DamageSource, float)/level", """
            public boolean actuallyHurt(ServerLevel level, DamageSource damageSource, float amount, org.bukkit.event.entity.EntityDamageEvent event) { // CraftBukkit - void -> boolean
        """);
        source.replace("Wolf/actuallyHurt(ServerLevel, DamageSource, float)/use super", """
                    super.actuallyHurt(level, damageSource, amount, event); // CraftBukkit
        """);
        source.insert("before Wolf/actuallyHurt(ServerLevel, DamageSource, float)/bodyArmorItem", """
                    if (event.isCancelled()) return false; // CraftBukkit - SPIGOT-7815: if the damage was cancelled, no need to run the wolf armor behaviour
        """);
        source.insert("tail Wolf/actuallyHurt(ServerLevel, DamageSource, float)", """
                return true; // CraftBukkit // Paper - return false ONLY if event was cancelled
        """);
        source.replace("Wolf/applyTamingSideEffects()/float_literal", """
                    this.setHealth(this.getMaxHealth()); // CraftBukkit - 40.0 -> getMaxHealth()
        """);
        source.replace("Wolf/mobInteract(Player, InteractionHand)/use f", """
                        this.heal(2.0F * f, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.EATING); // CraftBukkit
        """);
        source.replace("Wolf/mobInteract(Player, InteractionHand)/call setTarget", """
                                this.setTarget(null, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FORGOT_TARGET, true); // CraftBukkit - reason
        """);
        source.insert("before Wolf/mobInteract(Player, InteractionHand)/use serverLevel", """
                            this.forceDrops = true; // CraftBukkit
        """);
        source.insert("after Wolf/mobInteract(Player, InteractionHand)/use serverLevel", """
                            this.forceDrops = false; // CraftBukkit
        """);
        source.insert("before Wolf/mobInteract(Player, InteractionHand)/call setCollarColor", """
                        // Paper start - Add EntityDyeEvent and CollarColorable interface
                        final io.papermc.paper.event.entity.EntityDyeEvent event = new io.papermc.paper.event.entity.EntityDyeEvent(this.getBukkitEntity(), org.bukkit.DyeColor.getByWoolData((byte) dyeColor.getId()), (org.bukkit.entity.Player) player.getBukkitEntity());
                        if (!event.callEvent()) {
                            return InteractionResult.FAIL;
                        }
                        dyeColor = DyeColor.byId(event.getColor().getWoolData());
                        // Paper end - Add EntityDyeEvent and CollarColorable interface
        """);
        source.replace("head Wolf/tryToTame(Player)", "after Wolf/tryToTame(Player)/equal_to", """
                if (this.random.nextInt(3) == 0 && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTameEvent(this, player).isCancelled()) { // CraftBukkit - added event call and isCancelled check.
        """);
    }
}
