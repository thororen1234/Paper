package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawnerData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TrialSpawnerData/reset()", "after TrialSpawnerData/reset()/modifiers", """
            public void reset(TrialSpawner spawner) { // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        source.replace("TrialSpawnerData/reset()/assignment", """
                if (!spawner.getConfig().spawnPotentialsDefinition().isEmpty()) this.nextSpawnData = Optional.empty(); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        source.replace("TrialSpawnerData/resetAfterBecomingOminous(TrialSpawner, ServerLevel)/use Entity", """
                        entity.remove(Entity.RemovalReason.DISCARDED, org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - Add bukkit remove cause;
        """);
    }
}
