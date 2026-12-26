package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.21.1 {
            "after ThrownEgg/onHit(HitResult)/if [5/9]", "before ThrownEgg/onHit(HitResult)/i",
            //?} else {
            /*"after ThrownEgg/onHit(HitResult)/if [5/8]", "before ThrownEgg/onHit(HitResult)/i",
            *///?}
            """
                        // CraftBukkit end
                        // Paper start - Add ThrownEggHatchEvent
                        com.destroystokyo.paper.event.entity.ThrownEggHatchEvent event = new com.destroystokyo.paper.event.entity.ThrownEggHatchEvent((org.bukkit.entity.Egg) getBukkitEntity(), hatching, b0, hatchingType);
                        event.callEvent();
                        hatching = event.isHatching();
                        b0 = hatching ? event.getNumHatches() : 0; // If hatching is set to false, ensure child count is 0
                        hatchingType = event.getHatchingType();
                        // Paper end - Add ThrownEggHatchEvent

        """);
    }
}
