package io.papermc.paper.transforms.net.minecraft.world.entity.animal.axolotl;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Axolotl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Axolotl/applySupportingEffects(Player)/call removeEffect", "tail Axolotl/applySupportingEffects(Player)",
        //? if >= 1.20.4 {
            """
                player.removeEffect(MobEffects.DIG_SLOWDOWN, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // Paper - Add missing effect cause
        """);
        //?} else {
        /*    """
                player.removeEffect(MobEffects.DIG_SLOWDOWN, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.AXOLOTL); // Paper
        """);
        *///?}
    }
}
