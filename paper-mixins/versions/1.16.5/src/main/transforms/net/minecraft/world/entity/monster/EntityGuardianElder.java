package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityGuardianElder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityGuardianElder/mobTick()/conditional_or", """
                        if (new io.papermc.paper.event.entity.ElderGuardianAppearanceEvent(getBukkitEntity(), entityplayer.getBukkitEntity()).callEvent()) { // Paper - Add Guardian Appearance Event
        """);
        source.replace("after EntityGuardianElder/mobTick()/call isSilent", "after EntityGuardianElder/mobTick()/new MobEffect", """
                            entityplayer.addEffect(new MobEffect(mobeffectlist, 6000, 2), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.insert("after EntityGuardianElder/mobTick()/if [2/3]", """
                    } // Paper - Add Guardian Appearance Event
        """);
    }
}
