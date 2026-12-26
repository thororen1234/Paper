package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonSittingFlamingPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after DragonSittingFlamingPhase/doServerTick()/call addEffect", """
                    if (new com.destroystokyo.paper.event.entity.EnderDragonFlameEvent((org.bukkit.entity.EnderDragon) this.dragon.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud) this.flame.getBukkitEntity()).callEvent()) { // Paper
        """);
        source.insert("after DragonSittingFlamingPhase/doServerTick()/call addFreshEntity", """
                    // Paper start
                    } else {
                        this.end();
                    }
                    // Paper end
        """);
    }
}
