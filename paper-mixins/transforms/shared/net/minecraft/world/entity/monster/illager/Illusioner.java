package io.papermc.paper.transforms.net.minecraft.world.entity.monster.illager;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Illusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Illusioner/performRangedAttack(LivingEntity, float)/call getItemInHand", """
                net.minecraft.world.InteractionHand hand = ProjectileUtil.getWeaponHoldingHand(this, Items.BOW); // Paper - call EntityShootBowEvent
                ItemStack bowItem = this.getItemInHand(hand); // Paper - call EntityShootBowEvent
        """);
        source.replace("Illusioner/performRangedAttack(LivingEntity, float)/use Projectile", """
                    Projectile.Delayed<AbstractArrow> delayedEntity = Projectile.spawnProjectileUsingShootDelayed( // Paper - delayed
        """);
        source.insert("after Illusioner/performRangedAttack(LivingEntity, float)/call spawnProjectileUsingShoot", """

                    // Paper start - call EntityShootBowEvent
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, bowItem, arrow.getPickupItem(), arrow, hand, power, true);
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }

                    if (event.getProjectile() == arrow.getBukkitEntity()) {
                        delayedEntity.spawn();
                    }
                    // Paper end - call EntityShootBowEvent
        """);
        source.replace("Illusioner/IllusionerBlindnessSpellGoal/performSpellCasting()/call addEffect", """
                    Illusioner.this.getTarget().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400), Illusioner.this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Illusioner/IllusionerMirrorSpellGoal/performSpellCasting()/call addEffect", """
                    Illusioner.this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ILLUSION); // CraftBukkit
        """);
    }
}
