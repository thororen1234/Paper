package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RegenerationMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RegenerationMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/call heal", """
                    entity.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.MAGIC_REGEN); // CraftBukkit
        """);
    }
}
