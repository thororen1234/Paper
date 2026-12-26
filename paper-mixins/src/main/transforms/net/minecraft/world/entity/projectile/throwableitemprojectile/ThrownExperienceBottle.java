package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownExperienceBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownExperienceBottle/onHit(HitResult)/access PARTICLES_SPELL_POTION_SPLASH", """
                    Runnable afterEvent = () -> { // Paper - delay after event
        """);
        source.insert("after ThrownExperienceBottle/onHit(HitResult)/if [2/3]", "            }; // Paper - delay after event\n");
        source.insert("before ThrownExperienceBottle/onHit(HitResult)/blockHitResult", """
                    // Paper start - exp bottle event
                    org.bukkit.event.entity.ExpBottleEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExpBottleEvent(this, hitResult, xpCount);
                    xpCount = event.getExperience();
                    // Paper end - exp bottle event
        """);
        source.replace("ThrownExperienceBottle/onHit(HitResult)/use blockNormalHit", """
                        ExperienceOrb.awardWithDirection(level, hitResult.getLocation(), blockNormalHit, xpCount, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this); // Paper
        """);
        source.replace("ThrownExperienceBottle/onHit(HitResult)/call scale", """
                        ExperienceOrb.awardWithDirection(level, hitResult.getLocation(), this.getDeltaMovement().scale(-1.0), xpCount, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this); // Paper
        """);
        source.insert("after ThrownExperienceBottle/onHit(HitResult)/if [3/3]", """
                    // Paper start - exp bottle event
                    if (event.getShowEffect()) {
                        afterEvent.run();
                    }
                    // Paper end - exp bottle event
        """);
        source.replace("ThrownExperienceBottle/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
