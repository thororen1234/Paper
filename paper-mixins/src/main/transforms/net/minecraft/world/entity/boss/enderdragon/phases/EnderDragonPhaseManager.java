package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnderDragonPhaseManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EnderDragonPhaseManager/setPhase(EnderDragonPhase<?>)/target", """
            public void setPhase(EnderDragonPhase<?> target) { // CraftBukkit - Call EnderDragonChangePhaseEvent
        """);
        source.insert("before EnderDragonPhaseManager/setPhase(EnderDragonPhase<?>)/use DragonPhaseInstance", """
                    // CraftBukkit start - Call EnderDragonChangePhaseEvent
                    org.bukkit.event.entity.EnderDragonChangePhaseEvent event = new org.bukkit.event.entity.EnderDragonChangePhaseEvent(
                        (org.bukkit.craftbukkit.entity.CraftEnderDragon) this.dragon.getBukkitEntity(),
                        (this.currentPhase == null) ? null : org.bukkit.craftbukkit.entity.CraftEnderDragon.getBukkitPhase(this.currentPhase.getPhase()),
                        org.bukkit.craftbukkit.entity.CraftEnderDragon.getBukkitPhase(target)
                    );
                    if (!event.callEvent()) {
                        return;
                    }
                    target = org.bukkit.craftbukkit.entity.CraftEnderDragon.getMinecraftPhase(event.getNewPhase());
                    // CraftBukkit end

        """);
    }
}
