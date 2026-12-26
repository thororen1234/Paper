package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonStrafePlayerPhase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.21.1 {
        source.insert("before DragonStrafePlayerPhase/doServerTick()/call moveTo", """
                                dragonFireball.preserveMotion = true; // Paper - Fix Entity Teleportation and cancel velocity if teleported
        """);
        //?}
        source.insert("after DragonStrafePlayerPhase/doServerTick()/call moveTo", """
                                if (new com.destroystokyo.paper.event.entity.EnderDragonShootFireballEvent((org.bukkit.entity.EnderDragon) dragon.getBukkitEntity(), (org.bukkit.entity.DragonFireball) dragonFireball.getBukkitEntity()).callEvent()) // Paper - EnderDragon Events
        """);
        source.insert("after DragonStrafePlayerPhase/doServerTick()/call addFreshEntity", """
                                else dragonFireball.discard(null); // Paper - EnderDragon Events
        """);
    }
}
