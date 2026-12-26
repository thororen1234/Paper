package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityPufferFish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EntityPufferFish/tick()/if [3/7]", """
                        boolean increase = true; // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head EntityPufferFish/tick()/block [4/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 1).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before EntityPufferFish/tick()/if [4/7]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head EntityPufferFish/tick()/block [5/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 2).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("tail EntityPufferFish/tick()/block [5/8]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before EntityPufferFish/tick()/prefix_increment [1/2]", """
                        if (increase) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before EntityPufferFish/tick()/not_equal_to", """
                        } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("after EntityPufferFish/tick()/not_equal_to", """
                        boolean increase = true; // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head EntityPufferFish/tick()/block [7/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 1).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before EntityPufferFish/tick()/if [7/7]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("head EntityPufferFish/tick()/block [8/8]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), 0).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("tail EntityPufferFish/tick()/block [8/8]", """
                            } else { increase = false; } // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before EntityPufferFish/tick()/prefix_increment [2/2]", """
                        if (increase) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("tail EntityPufferFish/tick()/block [6/8]", """
                        } // Paper - Add PufferFishStateChangeEvent
        """);
        source.replace("after EntityPufferFish/a(EntityInsentient)/plus", "after EntityPufferFish/a(EntityInsentient)/multiply", """
                    entityinsentient.addEffect(new MobEffect(MobEffects.POISON, 60 * i, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("EntityPufferFish/pickup(EntityHuman)/multiply", """
                    entityhuman.addEffect(new MobEffect(MobEffects.POISON, 60 * i, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
