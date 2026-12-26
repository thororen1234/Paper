package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecartTNT/explosionSpeedFactor", """
            public boolean isIncendiary = false; // CraftBukkit - add field
        """);
        source.insert("before MinecartTNT/tick()/postfix_decrement", """
                    // Paper start - Configurable TNT height nerf
                    if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable TNT height nerf
        """);
        source.insert("before MinecartTNT/explode(DamageSource, double)/call explode", """
                    // CraftBukkit start
                    org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(
                        this.getBukkitEntity(),
                        (float) (this.explosionPowerBase + this.explosionSpeedFactor * this.random.nextDouble() * 1.5 * min),
                        this.isIncendiary
                    );
                    if (!event.callEvent()) {
                        this.fuse = -1;
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before MinecartTNT/explode(DamageSource, double)/plus", "after MinecartTNT/explode(DamageSource, double)/boolean_literal", """
                        event.getRadius(), // CraftBukkit - explosion prime event
                        event.getFire(), // CraftBukkit - explosion prime event
        """);
        source.replace("MinecartTNT/explode(DamageSource, double)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
