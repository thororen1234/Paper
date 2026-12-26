package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawnerState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/call reset",
        //? if >= 1.21.4 {
            """
                            data.reset(spawner); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        //?} else {
        /*    """
                            trialSpawnerData.reset(logic); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        *///?}
    }
}
