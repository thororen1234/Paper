package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownExperienceBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownExperienceBottle/onHit(HitResult)/call levelEvent", """
                    // CraftBukkit - moved to after event
        """);
        source.replace("before ThrownExperienceBottle/onHit(HitResult)/use i", "after ThrownExperienceBottle/onHit(HitResult)/call discard", """
                    // CraftBukkit start
                    org.bukkit.event.entity.ExpBottleEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExpBottleEvent(this, result, i);
                    i = event.getExperience();
                    if (event.getShowEffect()) {
                        this.level().levelEvent(net.minecraft.world.level.block.LevelEvent.PARTICLES_SPELL_POTION_SPLASH, this.blockPosition(), net.minecraft.world.item.alchemy.PotionContents.BASE_POTION_COLOR);
                    }
                    // CraftBukkit end
                    ExperienceOrb.award((ServerLevel)this.level(), this.position(), i, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, this.getOwner(), this); // Paper
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
