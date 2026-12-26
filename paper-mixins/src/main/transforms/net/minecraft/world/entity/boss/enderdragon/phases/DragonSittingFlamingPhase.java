package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonSittingFlamingPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DragonSittingFlamingPhase/doServerTick(ServerLevel)/call addFreshEntity", """
                    if (new com.destroystokyo.paper.event.entity.EnderDragonFlameEvent((org.bukkit.entity.EnderDragon) this.dragon.getBukkitEntity(), (org.bukkit.entity.AreaEffectCloud) this.flame.getBukkitEntity()).callEvent()) { // Paper - EnderDragon Events
        """);
        source.insert("after DragonSittingFlamingPhase/doServerTick(ServerLevel)/call addFreshEntity", """
                    // Paper start - EnderDragon Events
                    } else {
                        this.end();
                    }
                    // Paper end - EnderDragon Events
        """);
        source.replace("DragonSittingFlamingPhase/end()/call discard", """
                    this.flame.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
