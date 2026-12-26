package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AreaEffectCloud implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AreaEffectCloud/use LivingEntity", "after AreaEffectCloud/owner", """
            private net.minecraft.world.entity.LivingEntity owner;
        """);
        source.insert("before AreaEffectCloud/tick()", """
            // Paper start - EAR 2
            @Override
            public void inactiveTick() {
                super.inactiveTick();
                if (this.tickCount >= this.waitTime + this.duration) {
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
                }
            }
            // Paper end - EAR 2

        """);
        source.replace("head AreaEffectCloud/serverTick(ServerLevel)/block [2/23]", "tail AreaEffectCloud/serverTick(ServerLevel)/block [2/23]", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head AreaEffectCloud/serverTick(ServerLevel)/block [7/23]", "after AreaEffectCloud/serverTick(ServerLevel)/use this [9/32]", """
                                this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.insert("before AreaEffectCloud/serverTick(ServerLevel)/livingEntity", """
                                    List<org.bukkit.entity.LivingEntity> entities = new java.util.ArrayList<>(); // CraftBukkit
        """);
        source.insert("before AreaEffectCloud/serverTick(ServerLevel)/call put", """
                                                // CraftBukkit start
                                                entities.add((org.bukkit.entity.LivingEntity) livingEntity.getBukkitEntity());
                                            }
                                        }
                                    }
                                    org.bukkit.event.entity.AreaEffectCloudApplyEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callAreaEffectCloudApplyEvent(this, entities);
                                    if (!event.isCancelled()) {
                                        for (org.bukkit.entity.LivingEntity entity : event.getAffectedEntities()) {
                                            if (entity instanceof org.bukkit.craftbukkit.entity.CraftLivingEntity) {
                                                net.minecraft.world.entity.LivingEntity livingEntity = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) entity).getHandle();
                                                // CraftBukkit end
        """);
        source.replace("AreaEffectCloud/serverTick(ServerLevel)/call addEffect", """
                                                        livingEntity.addEffect(new MobEffectInstance(mobEffectInstance1), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AREA_EFFECT_CLOUD); // CraftBukkit
        """);
        source.replace("head AreaEffectCloud/serverTick(ServerLevel)/block [21/23]", "after AreaEffectCloud/serverTick(ServerLevel)/use this [27/32]", """
                                                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head AreaEffectCloud/serverTick(ServerLevel)/block [23/23]", "after AreaEffectCloud/serverTick(ServerLevel)/use this [32/32]", """
                                                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
