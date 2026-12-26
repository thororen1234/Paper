package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityThrownExpBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before EntityThrownExpBottle/a(MovingObjectPosition)/call a", "before EntityThrownExpBottle/a(MovingObjectPosition)/i", """
                    // CraftBukkit - moved to after event
                    // this.world.triggerEffect(2002, new BlockPosition(this), PotionUtil.a(Potions.b));
        """);
        source.insert("after EntityThrownExpBottle/a(MovingObjectPosition)/i", """

                    // CraftBukkit start
                    org.bukkit.event.entity.ExpBottleEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExpBottleEvent(this, i);
                    i = event.getExperience();
                    if (event.getShowEffect()) {
                        this.world.triggerEffect(2002, new BlockPosition(this), PotionUtil.a(Potions.b));
                    }
                    // CraftBukkit end
        """);
        source.replace("EntityThrownExpBottle/a(MovingObjectPosition)/call addEntity",
        //? if >= 1.12.2 {
            """
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, org.bukkit.entity.ExperienceOrb.SpawnReason.EXP_BOTTLE, getShooter(), this)); // Paper
        """);
        //?} else {
        /*    """
                        this.world.addEntity(new EntityExperienceOrb(this.world, this.locX, this.locY, this.locZ, j, true)); // Paper - add fromBottle flag
        """);
        *///?}
    }
}
