package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandEffect implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandEffect/a(CommandListenerWrapper, Collection<? extends Entity>, MobEffectList, Integer, int, boolean)/call addEffect", """
                        if (((EntityLiving) entity).addEffect(mobeffect, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
        source.replace("CommandEffect/a(CommandListenerWrapper, Collection<? extends Entity>)/instance_of", """
                    if (entity instanceof EntityLiving && ((EntityLiving) entity).removeAllEffects(org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
        source.replace("CommandEffect/a(CommandListenerWrapper, Collection<? extends Entity>, MobEffectList)/instance_of", """
                    if (entity instanceof EntityLiving && ((EntityLiving) entity).removeEffect(mobeffectlist, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.COMMAND)) { // CraftBukkit
        """);
    }
}
