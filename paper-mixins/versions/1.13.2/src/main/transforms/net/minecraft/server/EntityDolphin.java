package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityDolphin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head EntityDolphin/c/c()", "tail EntityDolphin/c/c()", """
                    this.c.addEffect(new MobEffect(MobEffects.DOLPHINS_GRACE, 100), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
        source.replace("after EntityDolphin/c/e()/equal_to", "after EntityDolphin/c/e()/new MobEffect", """
                        this.c.addEffect(new MobEffect(MobEffects.DOLPHINS_GRACE, 100), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
    }
}
