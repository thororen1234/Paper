package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Rabbit implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before Rabbit/RaidGardenGoal/tick()/if [4/5]", "head Rabbit/RaidGardenGoal/tick()/block [5/7]", """
                                if (!CraftEventFactory.callEntityChangeBlockEvent(this.rabbit, blockposition, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
