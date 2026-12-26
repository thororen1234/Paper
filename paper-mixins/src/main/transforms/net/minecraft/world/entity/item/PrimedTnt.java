package io.papermc.paper.transforms.net.minecraft.world.entity.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrimedTnt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PrimedTnt", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityRemoveEvent;
        import org.bukkit.event.entity.ExplosionPrimeEvent;
        // CraftBukkit end

        """);
        source.insert("after PrimedTnt/explosionPower", "    public boolean isIncendiary = false; // CraftBukkit\n");
        source.replace("PrimedTnt/<init>(Level, double, double, double, LivingEntity)/call getRandom", """
                double rot = this.getRandom().nextDouble() * (float) (Math.PI * 2); // Paper - Don't use level random in entity constructors
        """);
        if (source.version().equals("26.3")) {
            source.insert("before PrimedTnt/tick()/call handlePortal", """
                    if (this.level().spigotConfig.maxTntTicksPerTick > 0 && ++this.level().spigotConfig.currentPrimedTnt > this.level().spigotConfig.maxTntTicksPerTick) { return; } // Spigot
            """);
        } else {
            source.insert("before PrimedTnt/tick()/call handlePortal", """
                    if (this.level().paperConfig().fixes.maxTntPerTick > 0 && ++this.level().currentPrimedTnt > this.level().paperConfig().fixes.maxTntPerTick) { return; } // Paper - max TNT per tick
            """);
        }
        source.insert("before PrimedTnt/tick()/call scale", """
                // Paper start - Configurable TNT height nerf
                if (this.level().paperConfig().fixes.tntEntityHeightNerf.test(v -> this.getY() > v)) {
                    this.discard(EntityRemoveEvent.Cause.OUT_OF_WORLD);
                    return;
                }
                // Paper end - Configurable TNT height nerf
        """);
        source.replace("PrimedTnt/tick()/call discard", """
                    // CraftBukkit start - Need to reverse the order of the explosion and the entity death so we have a location for the event
                    //this.discard();
        """);
        source.insert("before PrimedTnt/tick()/block [5/6]", """
                    this.discard(EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
                    // CraftBukkit end
        """);
        if (source.version().equals("26.3")) {
            source.insert("after PrimedTnt/tick()/call setRequiresPrecisePosition", """
                    // Paper start - Option to prevent TNT from moving in water
                    if (!this.isRemoved() && this.wasTouchingWater && this.level().paperConfig().fixes.preventTntFromMovingInWater) {
                        this.syncVelocity = true;
                        this.needsSync = true;
                    }
                    // Paper end - Option to prevent TNT from moving in water
            """);
        } else {
            source.insert("after PrimedTnt/tick()/call setRequiresPrecisePosition", """
                    // Paper start - Option to prevent TNT from moving in water
                    if (!this.isRemoved() && this.isInWater() && this.level().paperConfig().fixes.preventTntFromMovingInWater) {
                        this.syncVelocity = true;
                        this.needsSync = true;
                    }
                    // Paper end - Option to prevent TNT from moving in water
            """);
        }
        source.insert("before PrimedTnt/explode()/call explode", """
                    // CraftBukkit start
                    ExplosionPrimeEvent event = CraftEventFactory.callExplosionPrimeEvent((org.bukkit.entity.Explosive) this.getBukkitEntity());
                    if (event.isCancelled()) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace("before PrimedTnt/explode()/access explosionPower", "after PrimedTnt/explode()/boolean_literal", """
                            event.getRadius(), // CraftBukkit
                            event.getFire(), // CraftBukkit
        """);
        source.insert("after PrimedTnt/getMoveSimulationType()", """

            // Paper start - Option to prevent TNT from moving in water
            @Override
            public boolean isPushedByFluid() {
                return !this.level().paperConfig().fixes.preventTntFromMovingInWater && super.isPushedByFluid();
            }
            // Paper end - Option to prevent TNT from moving in water
        """);
    }
}
