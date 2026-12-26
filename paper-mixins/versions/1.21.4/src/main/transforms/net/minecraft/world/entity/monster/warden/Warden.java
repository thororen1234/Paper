package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Warden implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Warden/applyDarknessAround(ServerLevel, Vec3, Entity, int)/use pos", "tail Warden/applyDarknessAround(ServerLevel, Vec3, Entity, int)", """
                MobEffectUtil.addEffectToPlayersAround(level, source, pos, radius, mobEffectInstance, 200, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.WARDEN); // CraftBukkit - Add EntityPotionEffectEvent.Cause
        """);
        source.insert("before Warden/increaseAngerAt(Entity, int, boolean)/use WardenAi", """
                    // Paper start - Add WardenAngerChangeEvent
                    int activeAnger = this.angerManagement.getActiveAnger(entity);
                    io.papermc.paper.event.entity.WardenAngerChangeEvent event = new io.papermc.paper.event.entity.WardenAngerChangeEvent((org.bukkit.entity.Warden) this.getBukkitEntity(), entity.getBukkitEntity(), activeAnger, Math.min(150, activeAnger + offset));
                    this.level().getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    offset = event.getNewAnger() - activeAnger;
                    // Paper end - Add WardenAngerChangeEvent
        """);
    }
}
