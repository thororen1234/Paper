package io.papermc.paper.transforms.net.minecraft.world.entity.animal.fish;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Pufferfish implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Pufferfish/tick()/call getPuffState [1/5]", "                boolean inflate = true; // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/call makeSound [1/4]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), STATE_MID).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/call getPuffState [2/5]", "                    } else { inflate = false; } // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/call makeSound [2/4]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), STATE_FULL).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("after Pufferfish/tick()/call setPuffState [2/4]", "                    } else { inflate = false; } // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/postfix_increment [1/2]", "                if (inflate) // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("after Pufferfish/tick()/not_equal_to", "                boolean deflate = true; // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/call makeSound [3/4]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), STATE_MID).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("before Pufferfish/tick()/call getPuffState [5/5]", "                    } else { deflate = false; } // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/call makeSound [4/4]", """
                            if (new io.papermc.paper.event.entity.PufferFishStateChangeEvent((org.bukkit.entity.PufferFish) getBukkitEntity(), STATE_SMALL).callEvent()) { // Paper - Add PufferFishStateChangeEvent
        """);
        source.insert("after Pufferfish/tick()/use STATE_SMALL", "                    } else { deflate = false; } // Paper - Add PufferFishStateChangeEvent\n");
        source.insert("before Pufferfish/tick()/postfix_increment [2/2]", "                if (deflate) // Paper - Add PufferFishStateChangeEvent\n");
        source.replace("Pufferfish/touch(ServerLevel, Mob)/call addEffect", """
                        mob.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Pufferfish/playerTouch(Player)/call addEffect", """
                        player.addEffect(new MobEffectInstance(MobEffects.POISON, 60 * puffState, 0), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
    }
}
