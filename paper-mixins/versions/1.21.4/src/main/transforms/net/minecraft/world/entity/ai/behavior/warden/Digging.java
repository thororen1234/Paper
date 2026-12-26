package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior.warden;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Digging implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Digging/stop(ServerLevel, E, long)/use Entity", """
                    entity.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - Add bukkit remove cause
        """);
    }
}
