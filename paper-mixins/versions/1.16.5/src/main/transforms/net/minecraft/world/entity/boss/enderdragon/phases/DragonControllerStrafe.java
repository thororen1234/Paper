package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonControllerStrafe implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DragonControllerStrafe/c()/call addEntity", """
                                if (new com.destroystokyo.paper.event.entity.EnderDragonShootFireballEvent((org.bukkit.entity.EnderDragon) a.getBukkitEntity(), (org.bukkit.entity.DragonFireball) entitydragonfireball.getBukkitEntity()).callEvent()) // Paper
        """);
        source.insert("after DragonControllerStrafe/c()/call addEntity", """
                                else entitydragonfireball.die(); // Paper
        """);
    }
}
