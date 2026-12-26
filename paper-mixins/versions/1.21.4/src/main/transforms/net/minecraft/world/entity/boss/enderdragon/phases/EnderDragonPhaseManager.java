package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonPhaseManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnderDragonPhaseManager/setPhase(EnderDragonPhase<?>)/type_cast", """
                    // CraftBukkit start - Call EnderDragonChangePhaseEvent
                    org.bukkit.event.entity.EnderDragonChangePhaseEvent event = new org.bukkit.event.entity.EnderDragonChangePhaseEvent(
                        (org.bukkit.craftbukkit.entity.CraftEnderDragon) this.dragon.getBukkitEntity(),
                        (this.currentPhase == null) ? null : org.bukkit.craftbukkit.entity.CraftEnderDragon.getBukkitPhase(this.currentPhase.getPhase()),
                        org.bukkit.craftbukkit.entity.CraftEnderDragon.getBukkitPhase(phase)
                    );
                    if (!event.callEvent()) {
                        return;
                    }
                    phase = org.bukkit.craftbukkit.entity.CraftEnderDragon.getMinecraftPhase(event.getNewPhase());
                    // CraftBukkit end

        """);
    }
}
