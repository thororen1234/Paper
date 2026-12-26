package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaturationMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("SaturationMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/call eat", """
                    // CraftBukkit start
                    int oldFoodLevel = player.getFoodData().getFoodLevel();
                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(player, amplification + 1 + oldFoodLevel);
                    if (!event.isCancelled()) {
                        player.getFoodData().eat(event.getFoodLevel() - oldFoodLevel, 1.0F);
                    }

                    ((org.bukkit.craftbukkit.entity.CraftPlayer) player.getBukkitEntity()).sendHealthUpdate();
                    // CraftBukkit end
        """);
    }
}
