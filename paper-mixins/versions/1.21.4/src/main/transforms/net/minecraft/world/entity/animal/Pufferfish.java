package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pufferfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Pufferfish/tick()/if [3/7]", """
                        boolean increase = true; // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head Pufferfish/tick()/block [4/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 1).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/if [4/7]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head Pufferfish/tick()/block [5/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 2).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("tail Pufferfish/tick()/block [5/8]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/use this [9/17]", """
                        if (increase) // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("after Pufferfish/tick()/not_equal_to", """
                        boolean increase = true; // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head Pufferfish/tick()/block [7/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 1).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/if [7/7]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head Pufferfish/tick()/block [8/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 0).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("tail Pufferfish/tick()/block [8/8]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/use this [17/17]", """
                        if (increase) // Paper - Add PufferFishStateChangeEvent
        """);
        source.replace("Pufferfish/touch(ServerLevel, Mob)/multiply", """
                    mob.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Pufferfish/playerTouch(Player)/multiply", """
                    entity.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
