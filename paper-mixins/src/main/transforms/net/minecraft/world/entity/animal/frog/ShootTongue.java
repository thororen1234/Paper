package io.papermc.paper.transforms.net.minecraft.world.entity.animal.frog;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ShootTongue implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ShootTongue/eatEntity(ServerLevel, Frog)/call remove", """
                            target.remove(Entity.RemovalReason.KILLED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DEATH); // CraftBukkit - add Bukkit remove cause
        """);
    }
}
