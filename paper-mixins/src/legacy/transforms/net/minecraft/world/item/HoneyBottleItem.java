package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HoneyBottleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HoneyBottleItem/finishUsingItem(ItemStack, Level, LivingEntity)/call removeEffect",
        //? if >= 1.20.4 {
            """
                    user.removeEffect(MobEffects.POISON, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper - Add missing effect cause
        """);
        //?} else {
        /*    """
                    user.removeEffect(MobEffects.POISON, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.FOOD); // Paper
        """);
        *///?}
    }
}
