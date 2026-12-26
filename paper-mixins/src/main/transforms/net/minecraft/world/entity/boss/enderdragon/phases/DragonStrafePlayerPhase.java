package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonStrafePlayerPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DragonStrafePlayerPhase/doServerTick(ServerLevel)/call isSilent", """
                                if (false && !this.dragon.isSilent()) { // Paper - EnderDragon Events; Fire after shoot fireball event
        """);
        source.insert("before DragonStrafePlayerPhase/doServerTick(ServerLevel)/call addFreshEntity", """
                                if (new com.destroystokyo.paper.event.entity.EnderDragonShootFireballEvent((org.bukkit.entity.EnderDragon) this.dragon.getBukkitEntity(), (org.bukkit.entity.DragonFireball) entity.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
                                    if (!this.dragon.isSilent()) level.levelEvent(null, LevelEvent.SOUND_DRAGON_FIREBALL, this.dragon.blockPosition(), 0); // Paper - EnderDragon Events; Fire after shoot fireball event
        """);
        source.insert("after DragonStrafePlayerPhase/doServerTick(ServerLevel)/call addFreshEntity", """
                                } else entity.discard(null); // Paper - EnderDragon Events
        """);
    }
}
