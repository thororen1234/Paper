package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EffectCommands implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EffectCommands/giveEffect(CommandSourceStack, Collection<? extends Entity>, Holder<MobEffect>, Integer, int, boolean)/type_cast", """
                        if (((LivingEntity)entity).addEffect(mobEffectInstance, source.getEntity(), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
        source.replace("EffectCommands/clearEffects(CommandSourceStack, Collection<? extends Entity>)/type_cast", """
                    if (entity instanceof LivingEntity && ((LivingEntity)entity).removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
        source.replace("EffectCommands/clearEffect(CommandSourceStack, Collection<? extends Entity>, Holder<MobEffect>)/type_cast", """
                    if (entity instanceof LivingEntity && ((LivingEntity)entity).removeEffect(effect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
    }
}
