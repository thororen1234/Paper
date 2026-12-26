package io.papermc.paper.transforms.net.minecraft.world.entity.vehicle.minecart;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MinecartTNT implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after MinecartTNT/explosionSpeedFactor", "    public boolean isIncendiary = false; // CraftBukkit\n");
        source.insert("before MinecartTNT/tick()/postfix_decrement", """
                    // Paper start - Configurable TNT height nerf
                    if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.OUT_OF_WORLD);
                        return;
                    }
                    // Paper end - Configurable TNT height nerf
        """);
        source.replace("before MinecartTNT/destroy(ServerLevel, DamageSource)/call primeFuse", "after MinecartTNT/destroy(ServerLevel, DamageSource)/call nextInt", """
                        this.primeFuse(source, this.random.nextInt(20) + this.random.nextInt(20)); // Paper - call EntityIgniteEvent
        """);
        source.insert("before MinecartTNT/explode(DamageSource, double)/call explode", """
                        // CraftBukkit start
                        org.bukkit.event.entity.ExplosionPrimeEvent event = new org.bukkit.event.entity.ExplosionPrimeEvent(
                            this.getBukkitEntity(),
                            (float) (this.explosionPowerBase + this.explosionSpeedFactor * this.random.nextDouble() * 1.5 * speed),
                            this.isIncendiary
                        );
                        if (!event.callEvent()) {
                            this.fuse = net.minecraft.world.entity.item.PrimedTnt.NO_FUSE;
                            return;
                        }
                        // CraftBukkit end
        """);
        source.replace("before MinecartTNT/explode(DamageSource, double)/call nextDouble", "after MinecartTNT/explode(DamageSource, double)/boolean_literal", """
                            event.getRadius(), // CraftBukkit - explosion prime event
                            event.getFire(), // CraftBukkit - explosion prime event
        """);
        source.replace("MinecartTNT/explode(DamageSource, double)/call discard [1/2]", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("MinecartTNT/explode(DamageSource, double)/call discard [2/2]", "                this.discard(null); // CraftBukkit\n");
        source.insert("before MinecartTNT/primeFuse(DamageSource)/call get", """
                // Paper start - add fuseTime param
                this.primeFuse(source, 80);
            }

            public void primeFuse(final @Nullable DamageSource source, int fuseTime) {
                // Paper end - add fuseTime param
        """);
        source.replace("MinecartTNT/primeFuse(DamageSource)/access fuse", """
                    // Paper start - call EntityIgniteEvent
                    fuseTime = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityIgniteEvent(this, fuseTime);
                    if (fuseTime == net.minecraft.world.entity.item.PrimedTnt.NO_FUSE) {
                        return;
                    }
                    this.fuse = fuseTime;
                    // Paper end - call EntityIgniteEvent
        """);
    }
}
