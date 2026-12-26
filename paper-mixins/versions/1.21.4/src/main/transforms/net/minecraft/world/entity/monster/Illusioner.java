package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Illusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Illusioner/performRangedAttack(LivingEntity, float)/use Projectile", """
                    // Paper start - EntityShootBowEvent
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getMainHandItem(), mobArrow.getPickupItem(), mobArrow, target.getUsedItemHand(), 0.8F, true);
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }

                    if (event.getProjectile() == mobArrow.getBukkitEntity()) {
        """);
        source.insert("after Illusioner/performRangedAttack(LivingEntity, float)/call spawnProjectileUsingShoot", """
                    }
                    // Paper end - EntityShootBowEvent
        """);
        source.replace("head Illusioner/IllusionerBlindnessSpellGoal/performSpellCasting()/block", "tail Illusioner/IllusionerBlindnessSpellGoal/performSpellCasting()", """
                    Illusioner.this.getTarget().addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 400), Illusioner.this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head Illusioner/IllusionerMirrorSpellGoal/performSpellCasting()/block", "tail Illusioner/IllusionerMirrorSpellGoal/performSpellCasting()", """
                    Illusioner.this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 1200), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ILLUSION); // CraftBukkit
        """);
    }
}
