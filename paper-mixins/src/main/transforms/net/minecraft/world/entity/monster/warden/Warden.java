package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Warden implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Warden/applyDarknessAround(ServerLevel, Vec3, Entity, int)/call addEffectToPlayersAround", """
                MobEffectUtil.addEffectToPlayersAround(level, source, position, darknessRadius, darkness, 200, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.WARDEN); // CraftBukkit - Add EntityPotionEffectEvent.Cause
        """);
        source.replace("Warden/increaseAngerAt(Entity, int, boolean)/entity", """
            public void increaseAngerAt(final @Nullable Entity entity, int amount, final boolean playSound) { // Paper - Add WardenAngerChangeEvent
        """);
        source.insert("before Warden/increaseAngerAt(Entity, int, boolean)/call setDigCooldown", """
                    // Paper start - Add WardenAngerChangeEvent
                    int activeAnger = this.angerManagement.getActiveAnger(entity);
                    io.papermc.paper.event.entity.WardenAngerChangeEvent event = new io.papermc.paper.event.entity.WardenAngerChangeEvent((org.bukkit.entity.Warden) this.getBukkitEntity(), entity.getBukkitEntity(), activeAnger, Math.min(150, activeAnger + amount));
                    this.level().getCraftServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    amount = event.getNewAnger() - activeAnger;
                    // Paper end - Add WardenAngerChangeEvent
        """);
    }
}
