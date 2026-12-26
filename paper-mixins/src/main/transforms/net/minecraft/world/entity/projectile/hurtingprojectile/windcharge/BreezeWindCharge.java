package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.hurtingprojectile.windcharge;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BreezeWindCharge implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BreezeWindCharge/explode(Vec3)/call level", """
                // Paper start - Fire event for WindCharge explosions
                org.bukkit.event.entity.ExplosionPrimeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExplosionPrimeEvent(this, RADIUS, false);
                if (event.isCancelled()) {
                    return;
                }
                // Paper end - Fire event for WindCharge explosions
        """);
        source.replace("before BreezeWindCharge/explode(Vec3)/float_literal", "after BreezeWindCharge/explode(Vec3)/boolean_literal", """
                        event.getRadius(), // Paper - Fire event for WindCharge explosions
                        event.getFire(), // Paper - Fire event for WindCharge explosions
        """);
    }
}
