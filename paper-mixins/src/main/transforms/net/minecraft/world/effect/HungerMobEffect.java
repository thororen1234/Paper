package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HungerMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HungerMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/call causeFoodExhaustion", """
                    player.causeFoodExhaustion(0.005F * (amplification + 1), org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.HUNGER_EFFECT); // CraftBukkit - EntityExhaustionEvent
        """);
    }
}
