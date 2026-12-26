package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.19.4 {
            "before ThrownEgg/onHit(HitResult)/if [6/8]",
            //?} else {
            /*"before ThrownEgg/onHit(HitResult)/if [6/7]",
            *///?}
            """
                        // Paper start
                        com.destroystokyo.paper.event.entity.ThrownEggHatchEvent event = new com.destroystokyo.paper.event.entity.ThrownEggHatchEvent((org.bukkit.entity.Egg) getBukkitEntity(), hatching, b0, hatchingType);
                        event.callEvent();

                        b0 = event.getNumHatches();
                        hatching = event.isHatching();
                        hatchingType = event.getHatchingType();
                        // Paper end
        """);
    }
}
