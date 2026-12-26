package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PotentSulfurBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PotentSulfurBlockEntity/call addDeltaMovement", """
                            // Paper start - add EntityPotentSulfurLaunchEvent
                            final Vec3 launchVelocity = new Vec3(0.0, GEYSER_LAUNCH_FORCE, 0.0);
                            if (io.papermc.paper.event.entity.EntityPotentSulfurLaunchEvent.getHandlerList().hasListeners()) {
                                io.papermc.paper.event.entity.EntityPotentSulfurLaunchEvent event = new io.papermc.paper.event.entity.EntityPotentSulfurLaunchEvent(
                                    entityToBeLaunched.getBukkitEntity(),
                                    org.bukkit.craftbukkit.block.CraftBlock.at(level, pos),
                                    org.bukkit.craftbukkit.util.CraftLocation.toBukkit(sourceBlock, level.getWorld()),
                                    org.bukkit.craftbukkit.util.CraftVector.toBukkit(launchVelocity)
                                );
                                event.callEvent();
                            }
                            entityToBeLaunched.addDeltaMovement(launchVelocity);
                            // Paper end - add EntityPotentSulfurLaunchEvent
        """);
    }
}
