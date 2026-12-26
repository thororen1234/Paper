package io.papermc.paper.transforms.net.minecraft.world.entity.monster.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Warden implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before Warden/increaseAngerAt(Entity, int, boolean)/use WardenAi",
            //?} else {
            /*"after Warden/increaseAngerAt(Entity, int, boolean)/call isNoAi",
            *///?}
            """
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
