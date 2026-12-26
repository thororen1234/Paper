package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonSittingFlamingPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "before DragonSittingFlamingPhase/doServerTick(ServerLevel)/call addFreshEntity",
            //?} else {
            /*"after DragonSittingFlamingPhase/doServerTick()/call addEffect",
            *///?}
            """
                    if (new com.destroystokyo.paper.event.entity.EnderDragonFlameEvent((org.bukkit.entity.EnderDragon) this.dragon.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud) this.flame.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
        """);
        source.insert(
            //? if >= 1.21.3 {
            "after DragonSittingFlamingPhase/doServerTick(ServerLevel)/call addFreshEntity",
            //?} else {
            /*"after DragonSittingFlamingPhase/doServerTick()/call addFreshEntity",
            *///?}
            """
                    // Paper start - EnderDragon Events
                    } else {
                        this.end();
                    }
                    // Paper end - EnderDragon Events
        """);
    }
}
