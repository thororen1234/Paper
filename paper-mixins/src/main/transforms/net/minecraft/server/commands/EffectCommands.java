package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EffectCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("EffectCommands/giveEffect(CommandSourceStack, Collection<? extends Entity>, Holder<MobEffect>, Integer, int, boolean)/call track", """
                            tracker.track(livingEntity, livingEntity.addEffect(instance, source.getEntity(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)); // CraftBukkit
            """);
            source.replace("EffectCommands/clearEffects(CommandSourceStack, Collection<? extends Entity>)/call track", """
                            tracker.track(livingEntity, livingEntity.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)); // CraftBukkit
            """);
            source.replace("EffectCommands/clearEffect(CommandSourceStack, Collection<? extends Entity>, Holder<MobEffect>)/call track", """
                            tracker.track(livingEntity, livingEntity.removeEffect(effectHolder, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)); // CraftBukkit
            """);
        } else {
            source.replace("EffectCommands/addEffects(Iterable<Holder<MobEffect>>, LivingEntity, Entity, Integer, int, boolean)/call addEffect", """
                        if (target.addEffect(instance, source, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
            """);
            source.replace("EffectCommands/clearEffects(CommandSourceStack, Collection<? extends Entity>)/call removeAllEffects", """
                            allRemoved = livingEntity.removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND); // CraftBukkit
            """);
            source.replace("EffectCommands/removeEffects(Iterable<Holder<MobEffect>>, LivingEntity)/call removeEffect", """
                        if (target.removeEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
            """);
        }
    }
}
