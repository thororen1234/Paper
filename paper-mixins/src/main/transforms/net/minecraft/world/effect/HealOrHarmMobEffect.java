package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class HealOrHarmMobEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("HealOrHarmMobEffect/applyEffectTick(ServerLevel, LivingEntity, int)/call max", """
                    mob.heal(Math.max(4 << amplification, 0), org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.MAGIC); // CraftBukkit
        """);
        source.insert("before HealOrHarmMobEffect/applyInstantaneousEffect(ServerLevel, Entity, Entity, LivingEntity, int, double)/call isInvertedHealAndHarm", """
                if (!new io.papermc.paper.event.entity.EntityEffectTickEvent(mob.getBukkitEntity(), org.bukkit.craftbukkit.potion.CraftPotionEffectType.minecraftToBukkit(this), amplification).callEvent()) { return; } // Paper - Add EntityEffectTickEvent
        """);
        source.replace("HealOrHarmMobEffect/applyInstantaneousEffect(ServerLevel, Entity, Entity, LivingEntity, int, double)/call heal", """
                    mob.heal(amount, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.MAGIC); // CraftBukkit
        """);
    }
}
