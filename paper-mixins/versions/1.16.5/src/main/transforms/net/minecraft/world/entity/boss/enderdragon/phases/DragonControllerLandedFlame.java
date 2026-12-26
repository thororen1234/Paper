package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonControllerLandedFlame implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DragonControllerLandedFlame/c()/while_loop", "after DragonControllerLandedFlame/c()/call isEmpty", """
                    while (this.a.world.isEmpty(blockposition_mutableblockposition ) && d2 > 0) { // Paper
        """);
        source.insert("after DragonControllerLandedFlame/c()/new MobEffect", """
                    if (new com.destroystokyo.paper.event.entity.EnderDragonFlameEvent((org.bukkit.entity.EnderDragon) this.a.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud) this.d.getBukkitEntity()).callEvent()) { // Paper
        """);
        source.insert("after DragonControllerLandedFlame/c()/call addEntity", """
                    } else {
                        this.removeAreaEffect();
                    }
        """);
        source.replace("before DragonControllerLandedFlame/e()", "before DragonControllerLandedFlame/e()/if", """
            public final void removeAreaEffect() { this.e(); } // Paper - OBFHELPER
            @Override public void e() {
        """);
    }
}
