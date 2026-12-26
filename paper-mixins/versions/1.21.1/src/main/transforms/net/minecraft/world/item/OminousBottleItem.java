package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class OminousBottleItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after OminousBottleItem/finishUsingItem(ItemStack, Level, LivingEntity)/integer", "after OminousBottleItem/finishUsingItem(ItemStack, Level, LivingEntity)/call addEffect", """
                    user.addEffect(new MobEffectInstance(MobEffects.BAD_OMEN, 120000, integer, false, false, true), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_DRINK); // Paper - Add missing effect cause
        """);
    }
}
