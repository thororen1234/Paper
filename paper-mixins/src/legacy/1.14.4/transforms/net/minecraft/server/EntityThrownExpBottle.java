package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityThrownExpBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityThrownExpBottle/a(MovingObjectPosition)/call a", "before EntityThrownExpBottle/a(MovingObjectPosition)/i", """
                    // CraftBukkit - moved to after event
                    // this.world.triggerEffect(2002, new BlockPosition(this), PotionUtil.a(Potions.WATER));
        """);
        source.insert("after EntityThrownExpBottle/a(MovingObjectPosition)/i", """

                    // CraftBukkit start
                    org.bukkit.event.entity.ExpBottleEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExpBottleEvent(this, i);
                    i = event.getExperience();
                    if (event.getShowEffect()) {
                        this.world.triggerEffect(2002, new BlockPosition(this), PotionUtil.a(Potions.WATER));
                    }
                    // CraftBukkit end
        """);
        //? if >= 1.15.2 {
        source.replace("EntityThrownExpBottle/a(MovingObjectPosition)/call locX", """
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX(), this.locY(), this.locZ(), j, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, getShooter(), this)); // Paper
        """);
        //?} else {
        /*source.replace("EntityThrownExpBottle/a(MovingObjectPosition)/call addEntity", """
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, getShooter(), this)); // Paper
        """);
        *///?}
    }
}
