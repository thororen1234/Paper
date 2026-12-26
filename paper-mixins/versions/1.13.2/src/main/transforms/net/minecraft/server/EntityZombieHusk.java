package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieHusk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityZombieHusk/B(Entity)/multiply", """
                    ((EntityLiving) entity).addEffect(new MobEffect(MobEffects.HUNGER, 140 * (int) f), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("head EntityZombieHusk/dE()", "before EntityZombieHusk/dE()/type_cast", """
                this.a(EntityTypes.ZOMBIE.create(world)); // Paper
        """);
    }
}
