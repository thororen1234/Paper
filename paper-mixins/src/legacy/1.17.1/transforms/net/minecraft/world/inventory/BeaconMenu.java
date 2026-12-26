package io.papermc.paper.transforms.net.minecraft.world.inventory;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeaconMenu implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BeaconMenu/updateEffects(int, int)/call hasItem", "before BeaconMenu/updateEffects(int, int)/call remove", """
                    // Paper start
                    io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent event = new io.papermc.paper.event.player.PlayerChangeBeaconEffectEvent((org.bukkit.entity.Player) this.player.player.getBukkitEntity(), org.bukkit.potion.PotionEffectType.getById(primaryEffectId), org.bukkit.potion.PotionEffectType.getById(secondaryEffectId), this.access.getLocation().getBlock());
                    if (event.callEvent()) {
                        this.beaconData.set(1, event.getPrimary() == null ? 0 : event.getPrimary().getId());
                        this.beaconData.set(2, event.getSecondary() == null ? 0 : event.getSecondary().getId());
                        if (!event.willConsumeItem()) return;
        """);
        source.insert(
            //? if >= 1.18.2 {
            "after BeaconMenu/updateEffects(int, int)/call execute",
            //?} else {
            /*"after BeaconMenu/updateEffects(int, int)/call remove",
            *///?}
            """
                    }
                    // Paper end
        """);
    }
}
