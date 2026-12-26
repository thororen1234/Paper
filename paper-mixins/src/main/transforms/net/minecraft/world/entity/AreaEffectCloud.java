package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AreaEffectCloud implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before AreaEffectCloud/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.duration != INFINITE_DURATION && this.tickCount - this.waitTime >= this.duration) {
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                }
            }
            // Paper end - EAR 2

        """);
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call discard [1/4]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call discard [2/4]", """
                                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        if (source.version().equals("26.3")) {
            source.insert("before AreaEffectCloud/serverTick(ServerLevel)/entity", """
                                        List<org.bukkit.entity.LivingEntity> bukkitEntities = new java.util.ArrayList<>(); // CraftBukkit
            """);
            source.insert("before AreaEffectCloud/serverTick(ServerLevel)/call put", """
                                                    // CraftBukkit start
                                                    bukkitEntities.add(entity.getBukkitEntity());
                                                }
                                            }
                                        }
                                        org.bukkit.event.entity.AreaEffectCloudApplyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callAreaEffectCloudApplyEvent(this, bukkitEntities);
                                        if (!event.isCancelled()) {
                                            for (org.bukkit.entity.LivingEntity bukkitLivingEntity : event.getAffectedEntities()) {
                                                if (bukkitLivingEntity instanceof org.bukkit.craftbukkit.entity.CraftLivingEntity craftLivingEntity) {
                                                    LivingEntity entity = craftLivingEntity.getHandle();
                                                    // CraftBukkit end
            """);
        } else {
            source.insert("before AreaEffectCloud/serverTick(ServerLevel)/entity", """
                                        List<org.bukkit.entity.LivingEntity> bukkitEntities = new java.util.ArrayList<>(); // CraftBukkit
                                        // Paper start - match vanilla cloud shrinking
                                        float walkRadius = radius;
                                        int walkDuration = this.duration;
                                        // Paper end - match vanilla cloud shrinking
            """);
            source.replace("AreaEffectCloud/serverTick(ServerLevel)/use dist", """
                                                if (dist <= walkRadius * walkRadius) { // Paper - match vanilla cloud shrinking
                                                    // CraftBukkit start
                                                    bukkitEntities.add(entity.getBukkitEntity());
                                                    // Paper start - match vanilla cloud shrinking
                                                    if (this.radiusOnUse != 0.0F) {
                                                        walkRadius += this.radiusOnUse;
                                                        if (walkRadius < 0.5F) {
                                                            break;
                                                        }
                                                    }

                                                    if (this.durationOnUse != 0 && walkDuration != INFINITE_DURATION) {
                                                        walkDuration = walkDuration + this.durationOnUse;
                                                        if (walkDuration <= 0) {
                                                            break;
                                                        }
                                                    }
                                                    // Paper end - match vanilla cloud shrinking
                                                }
                                            }
                                        }
                                        org.bukkit.event.entity.AreaEffectCloudApplyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callAreaEffectCloudApplyEvent(this, bukkitEntities);
                                        if (!event.isCancelled()) {
                                            for (org.bukkit.entity.LivingEntity bukkitLivingEntity : event.getAffectedEntities()) {
                                                if (bukkitLivingEntity instanceof org.bukkit.craftbukkit.entity.CraftLivingEntity craftLivingEntity) {
                                                    LivingEntity entity = craftLivingEntity.getHandle();
                                                    // CraftBukkit end
            """);
        }
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call addEffect", """
                                                        entity.addEffect(new MobEffectInstance(effect), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AREA_EFFECT_CLOUD); // CraftBukkit
        """);
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call discard [3/4]", """
                                                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call discard [4/4]", """
                                                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
