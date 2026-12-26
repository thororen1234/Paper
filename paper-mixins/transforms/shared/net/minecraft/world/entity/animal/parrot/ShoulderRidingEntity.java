package io.papermc.paper.transforms.net.minecraft.world.entity.animal.parrot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShoulderRidingEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShoulderRidingEntity/setEntityOnShoulder(ServerPlayer)/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
