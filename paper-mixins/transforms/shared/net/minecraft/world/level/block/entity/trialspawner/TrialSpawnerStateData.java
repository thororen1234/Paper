package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawnerStateData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TrialSpawnerStateData/resetAfterBecomingOminous(TrialSpawner, ServerLevel)/call remove", """
                        entity.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - Add bukkit remove cause;
        """);
    }
}
