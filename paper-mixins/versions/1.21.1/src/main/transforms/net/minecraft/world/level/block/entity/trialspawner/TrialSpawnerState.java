package io.papermc.paper.transforms.net.minecraft.world.level.block.entity.trialspawner;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TrialSpawnerState implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/block [3/27]", "before TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/yield [1/15]", """
                            trialSpawnerData.reset(logic); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        source.replace("head TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/block [7/27]", "before TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/yield [4/15]", """
                            trialSpawnerData.reset(logic); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
        source.replace("after TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/call removeOminous", "before TrialSpawnerState/tickAndGetNext(BlockPos, TrialSpawner, ServerLevel)/yield [14/15]", """
                            trialSpawnerData.reset(logic); // Paper - Fix TrialSpawner forgets assigned mob; MC-273635
        """);
    }
}
