package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityThrownExpBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after EntityThrownExpBottle/a(MovingObjectPosition)/logical_complement", "before EntityThrownExpBottle/a(MovingObjectPosition)/i", """
                    // CraftBukkit - moved to after event
                    // this.world.triggerEffect(2002, this.getChunkCoordinates(), PotionUtil.a(Potions.WATER));
        """);
        source.insert("after EntityThrownExpBottle/a(MovingObjectPosition)/i", """

                    // CraftBukkit start
                    org.bukkit.event.entity.ExpBottleEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExpBottleEvent(this, i);
                    i = event.getExperience();
                    if (event.getShowEffect()) {
                        this.world.triggerEffect(2002, this.getChunkCoordinates(), PotionUtil.a(Potions.WATER));
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityThrownExpBottle/a(MovingObjectPosition)/call locX", """
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY(), this.locZ(), j, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, getShooter(), this)); // Paper
        """);
    }
}
