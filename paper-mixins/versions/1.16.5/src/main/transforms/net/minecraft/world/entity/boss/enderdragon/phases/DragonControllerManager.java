package io.papermc.paper.transforms.net.minecraft.world.entity.boss.enderdragon.phases;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DragonControllerManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Logger", """

        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftEnderDragon;
        import org.bukkit.event.entity.EnderDragonChangePhaseEvent;
        // CraftBukkit end
        """);
        source.insert("after DragonControllerManager/setControllerPhase(DragonControllerPhase<?>)/if [2/3]", """

                    // CraftBukkit start - Call EnderDragonChangePhaseEvent
                    EnderDragonChangePhaseEvent event = new EnderDragonChangePhaseEvent(
                            (CraftEnderDragon) this.enderDragon.getBukkitEntity(),
                            (this.currentDragonController == null) ? null : CraftEnderDragon.getBukkitPhase(this.currentDragonController.getControllerPhase()),
                            CraftEnderDragon.getBukkitPhase(dragoncontrollerphase)
                    );
                    this.enderDragon.world.getServer().getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        return;
                    }
                    dragoncontrollerphase = CraftEnderDragon.getMinecraftPhase(event.getNewPhase());
                    // CraftBukkit end
        """);
        source.replace("before DragonControllerManager/b(DragonControllerPhase<T>)/return", "tail DragonControllerManager/b(DragonControllerPhase<T>)", """
                return (T) this.dragonControllers[i]; // CraftBukkit - decompile error
        """);
    }
}
