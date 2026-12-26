package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawnerData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before TrialSpawnerData/reset()", "after TrialSpawnerData/reset()/modifiers", """
            public void reset(TrialSpawner logic) { // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        source.replace("TrialSpawnerData/reset()/assignment", """
                if (!logic.getConfig().spawnPotentialsDefinition().isEmpty()) this.nextSpawnData = Optional.empty(); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
    }
}
