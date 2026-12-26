package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EyeOfEnder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EyeOfEnder/signalTo(Vec3)/call subtract", """
                // Paper start - Change EyeOfEnder target without changing other things
                this.signalTo(target, true);
            }

            public void signalTo(final Vec3 target, final boolean update) {
                // Paper end - Change EyeOfEnder target without changing other things
        """);
        source.insert("before EyeOfEnder/signalTo(Vec3)/access life", "        if (update) { // Paper - Change EyeOfEnder target without changing other things\n");
        source.insert("after EyeOfEnder/signalTo(Vec3)/call nextInt", "        } // Paper - Change EyeOfEnder target without changing other things\n");
        source.replace("EyeOfEnder/tick()/call discard", """
                        this.discard(this.surviveAfterDeath ? org.bukkit.event.entity.EntityRemoveEvent.Cause.DROP : org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
